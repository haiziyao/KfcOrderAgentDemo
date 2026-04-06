package com.hzy.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.hzy.entity.Item;
import com.hzy.result.Result;

public interface ItemService extends IService<Item> {
    Result<Long> getstore(int id);
}