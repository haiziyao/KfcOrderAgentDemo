package com.hzy.ai.controller;

import com.hzy.ai.memory.RedisChatMemoryRepository;
import com.hzy.ai.tools.ItemTools;
import com.hzy.result.Result;
import com.hzy.service.ItemService;
import com.hzy.service.KfcOrderService;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 作者：亥子曜
 * -后之览者，亦将有感于斯文
 */

@RestController
@RequestMapping("ai")
public class AIOrderController {


    private final RedisVectorStore vectorStore;

    private final ChatClient chatClient;

    private final RedisChatMemoryRepository chatMemoryRepository;

    private final ItemTools itemTools;


    public AIOrderController(ChatClient.Builder builder, RedisVectorStore vectorStore,
                             StringRedisTemplate stringRedisTemplate, ItemTools itemTools
                             ) {
        this.itemTools = itemTools;
        this.vectorStore = vectorStore;
        this.chatMemoryRepository = new RedisChatMemoryRepository(stringRedisTemplate);
        // RAG增强
        VectorStoreDocumentRetriever vectorStoreDocumentRetriever = VectorStoreDocumentRetriever.builder()
                .vectorStore(vectorStore)
                .topK(5)
                .similarityThreshold(0.6)
                .build();
        RetrievalAugmentationAdvisor advisor = RetrievalAugmentationAdvisor.builder()
                .documentRetriever(vectorStoreDocumentRetriever)
                .build();

        // Memory增强
        MessageWindowChatMemory memory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(chatMemoryRepository)
                .maxMessages(150)
                .build();
        MessageChatMemoryAdvisor memoryAdvisor = MessageChatMemoryAdvisor.builder(memory)
                .build();


        this.chatClient = builder
                .defaultAdvisors(advisor, memoryAdvisor)
                .defaultTools(itemTools)
                .build();
    }


    @GetMapping("/import")
    public String importData() {
        try {

            ClassPathResource resource = new ClassPathResource("QA.csv");
            InputStreamReader isr = new InputStreamReader(resource.getInputStream());

            CSVParser csvParser = CSVFormat.DEFAULT.builder()
                    .setHeader()
                    .setSkipHeaderRecord(true)
                    .build()
                    .parse(isr);

            List<Document> documents = new ArrayList<Document>();

            for (CSVRecord record : csvParser) {

                String question = record.get("问题");
                String answer = record.get("回答");
                String content = "问题:" + question + "\n回答:" + answer;
                Document document = new Document(content);
                documents.add(document);
            }
            csvParser.close();

            vectorStore.add(documents);
            return "成功导入 " + documents.size()+ "条数据到向量数据库";

        }catch (Exception e) {
            e.printStackTrace();
            return "导入失败"+e.getMessage();
        }
    }

    @GetMapping("/ask")
    public Result<String> ask(@RequestParam("question") String question,
                              @RequestParam("conversationID" ) String conversationID) {

        String content = chatClient.prompt()
                .system("""
                    你是KFC餐厅的服务员，请始终使用中文回答用户问题。
                    
                    严格遵守以下优先级：
                    1. 用户当前问题如果涉及“我”“刚才”“之前”“记得吗”等表达，必须先检查历史会话。
                    2. 历史会话中一旦存在明确答案，直接回答，不要说不知道，不要转移话题。
                    3. 只有在历史会话无法回答时，才使用检索到的知识内容（embedding/RAG）。
                    4. 如果历史会话和检索知识都无法回答，才能说不知道。
                    5. 涉及商品、价格、库存、推荐时，优先参考检索知识。
                    6. 回答简洁、自然、口语化。
                    """)
                .user(question)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationID))
                .call()
                .content();
        return Result.ok(content);
    }

    @GetMapping("/ask-flux")
    public Flux<String> askOrign(@RequestParam("question") String question,
                                 @RequestParam("conversationID" ) String conversationID) {

         return chatClient.prompt()
                 .system("""
                    你是KFC餐厅的服务员，请始终使用中文回答用户问题。
                    
                    严格遵守以下优先级：
                    1. 用户当前问题如果涉及“我”“刚才”“之前”“记得吗”等表达，必须先检查历史会话。
                    2. 历史会话中一旦存在明确答案，直接回答，不要说不知道，不要转移话题。
                    3. 只有在历史会话无法回答时，才使用检索到的知识内容（embedding/RAG）。
                    4. 如果历史会话和检索知识都无法回答，才能说不知道。
                    5. 涉及商品、价格、库存、推荐时，优先参考检索知识。
                    6. 回答简洁、自然、口语化。
                    """)
                 .user(question)
                 .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationID))
                 .stream().content();
    }

}
