package com.hzy.controller;

import com.hzy.entity.KfcOrder;
import com.hzy.result.Result;
import com.hzy.service.KfcOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 作者：亥子曜
 * -后之览者，亦将有感于斯文
 */


@Controller("/order")
public class KfcOrderController {

    @Autowired
    private KfcOrderService kfcOrderService;

    @PostMapping("/make")
    public Result insertKfcOrder(@RequestBody KfcOrder order) {
        kfcOrderService.save(order);
        return Result.ok();
    }
}
