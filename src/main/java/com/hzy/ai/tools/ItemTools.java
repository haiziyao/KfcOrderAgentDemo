package com.hzy.ai.tools;

import com.hzy.entity.KfcOrder;
import com.hzy.entity.Trade;
import com.hzy.result.Result;
import com.hzy.service.ItemService;
import com.hzy.service.KfcOrderService;
import com.hzy.service.TradeService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * 作者：亥子曜
 * -后之览者，亦将有感于斯文
 */


@Component
public class ItemTools {


    private StringRedisTemplate stringRedisTemplate;

    private ItemService itemService;

    private KfcOrderService kfcOrderService;
    private TradeService tradeService;

    public ItemTools(StringRedisTemplate stringRedisTemplate, ItemService itemService,
                     KfcOrderService kfcOrderService, TradeService tradeService) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.itemService = itemService;
        this.kfcOrderService = kfcOrderService;
        this.tradeService = tradeService;
    }


    @Tool(description = "通过商品id获取库存")
    public Result<Long> getStockById(@ToolParam(description = "商品id,比如 1")
                               String id) {
        Result<Long> result = itemService.getstore(Integer.parseInt(id));
        return result;
    }


    @Tool(description = "获取所有商品和对应的id")
    public String getIds( ) {

        return "1,香辣鸡腿堡\n" +
                "2,新奥尔良鸡腿堡\n" +
                "3,深海鳕鱼堡\n" +
                "4,劲脆鸡腿\n" +
                "5,黄金鸡块（6块）\n" +
                "6,薯条（中）\n" +
                "7,薯条（大）\n" +
                "8,可乐（中）\n" +
                "9,可乐（大）\n" +
                "10,橙汁\n" +
                "11,香辣鸡翅（2块）\n" +
                "12,蛋挞\n" +
                "13,老北京鸡肉卷\n" +
                "14,牛肉汉堡\n" +
                "15,咖啡\n";
    }

    @Tool(description = "下订单")
    public Result makeOrder(@ToolParam(description = "用户id,比如“001”") String userId,
                            @ToolParam(description = "商品id,比如 1") String itemId,
                            @ToolParam(description = "商品金额,比如 10.0") String amount,
                            @ToolParam(description = "备注,没有备注信息就传入“无备注”") String remark
    ) {

        KfcOrder kfcOrder = new KfcOrder();
        kfcOrder.setUserId(Long.parseLong(userId));
        kfcOrder.setOrderNo(UUID.randomUUID().toString());
        kfcOrder.setTotalAmount(BigDecimal.valueOf(Double.parseDouble(amount)));
        kfcOrder.setRemark(remark);
        kfcOrder.setStatus("已下单");
        kfcOrderService.save(kfcOrder);
        Trade trade = new Trade();
        trade.setItemId(Long.parseLong(itemId));
        trade.setOrderId(kfcOrder.getId());
        trade.setPrice(BigDecimal.valueOf(Double.parseDouble(amount)));
        trade.setQuantity(1);
        tradeService.save(trade);
        return Result.ok();
    }


}
