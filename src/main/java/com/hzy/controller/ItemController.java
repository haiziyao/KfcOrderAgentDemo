package com.hzy.controller;

import com.hzy.result.Result;
import com.hzy.service.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 作者：亥子曜
 * -后之览者，亦将有感于斯文
 */

@RestController
@RequestMapping("/item")
public class ItemController {

    @Autowired
    private ItemService itemService;

    @GetMapping("/store/{id}")
    public Result<Long> store(@PathVariable int id) {
        return itemService.getstore(id);
    }

}
