package com.hzy.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hzy.entity.Item;
import com.hzy.mapper.ItemMapper;
import com.hzy.result.Result;
import com.hzy.service.ItemService;
import com.hzy.utils.EntityConstants;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class ItemServiceImpl extends ServiceImpl<ItemMapper, Item> implements ItemService {

    @Autowired
    private ItemMapper itemMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result<Long> getstore(int id) {

        String key = EntityConstants.PRE_FIX_ENTITY+id;

        // 查redis看有没有东西
        String s = stringRedisTemplate.opsForValue().get(key);
        if(!ObjectUtils.isEmpty(s)){
            log.debug("Redis find!  "+key+"的库存是"+s);
            return Result.ok(Long.parseLong(s));
        }
        // redis没有，去数据库查
        Item item = itemMapper.selectById(id);
        if(ObjectUtils.isEmpty(item)){
            log.debug("Your id is not have a store, id:"+id);
           return Result.fail();
        }

        stringRedisTemplate.opsForValue().set(key,item.getStock().toString());
        return Result.ok(item.getStock());
    }
}