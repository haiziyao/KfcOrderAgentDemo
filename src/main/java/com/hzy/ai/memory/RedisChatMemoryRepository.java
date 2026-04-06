package com.hzy.ai.memory;

import com.alibaba.fastjson.JSON;
import com.hzy.utils.EntityConstants;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;

import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;


/**
 * 作者：亥子曜
 * -后之览者，亦将有感于斯文
 */

public class RedisChatMemoryRepository implements ChatMemoryRepository {


    private final StringRedisTemplate stringRedisTemplate;

    public RedisChatMemoryRepository(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public List<String> findConversationIds() {

        Set<String> idList = stringRedisTemplate.opsForSet().members(EntityConstants.CONV_LIST);
        return idList == null ? List.of() : new ArrayList<String>(idList);
    }

    @Override
    public List<Message> findByConversationId(String conversationId) {
        String key = EntityConstants.CONV_ID + conversationId;
        if (!findConversationIds().contains(conversationId)){
            return List.of();
        }
        List<String> list = stringRedisTemplate.opsForList().range(key, 0, -1);
        if (list == null || list.isEmpty()){
            return List.of();
        }

        return list.stream()
                .map(v -> JSON.parseObject(v, MemoryMessageRecord.class))
                .map(MemoryMessageRecord::toMessage)
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public void saveAll(String conversationId, List<Message> messages) {
        String key = EntityConstants.CONV_ID + conversationId;

        if (!findConversationIds().contains(conversationId)) {
            stringRedisTemplate.opsForSet().add(EntityConstants.CONV_LIST, conversationId);
        }

        if (messages == null || messages.isEmpty()) {
            stringRedisTemplate.delete(key);
            return;
        }

        Long size = stringRedisTemplate.opsForList().size(key);
        int redisSize = size == null ? 0 : size.intValue();

        if (messages.size() < redisSize) {
            // 这里策略可以更复杂，懒得管了

            stringRedisTemplate.delete(key);
            messages.stream()
                    .map(MemoryMessageRecord::toRecord)
                    .filter(Objects::nonNull)
                    .map(JSON::toJSONString)
                    .forEach(json -> stringRedisTemplate.opsForList().rightPush(key, json));
            return;
        }

        if (messages.size() == redisSize) {
            return;
        }

        messages.stream()
                .skip(redisSize)
                .map(MemoryMessageRecord::toRecord)
                .filter(Objects::nonNull)
                .map(JSON::toJSONString)
                .forEach(json -> stringRedisTemplate.opsForList().rightPush(key, json));
    }


    @Override
    public void deleteByConversationId(String conversationId) {
        stringRedisTemplate.opsForSet().remove(EntityConstants.CONV_LIST, conversationId);
        stringRedisTemplate.delete(EntityConstants.CONV_ID + conversationId);
    }


}
