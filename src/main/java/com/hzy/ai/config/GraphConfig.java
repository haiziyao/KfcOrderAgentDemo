//package com.hzy.ai.config;
//
//import com.alibaba.cloud.ai.graph.CompiledGraph;
//import com.alibaba.cloud.ai.graph.KeyStrategyFactory;
//import com.alibaba.cloud.ai.graph.KeyStrategyFactoryBuilder;
//import com.alibaba.cloud.ai.graph.StateGraph;
//import com.alibaba.cloud.ai.graph.exception.GraphStateException;
//import org.springframework.ai.chat.client.ChatClient;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
///**
// * 作者：亥子曜
// * -后之览者，亦将有感于斯文
// */
//
//
//@Configuration
//public class GraphConfig {
//
//    private final ChatClient chatClient;
//    public GraphConfig(ChatClient.Builder builder) {
//        this.chatClient = builder.build();
//    }
//
//
//    @Bean("CopyWritingGraph")
//    public CompiledGraph copyWritingGraph() throws GraphStateException {
//
//        KeyStrategyFactory keyStrategyFactory = new KeyStrategyFactoryBuilder()
//                .build();
//
//        StateGraph stateGraph = new StateGraph("CopyWritingGraph", keyStrategyFactory);
//
//        return stateGraph.compile();
//    }
//
//
//}
