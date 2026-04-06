-- 订单表
CREATE TABLE `kfc_order` (
                             `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
                             `user_id` BIGINT NOT NULL COMMENT '用户ID',
                             `order_no` VARCHAR(64) NOT NULL UNIQUE COMMENT '订单号',
                             `total_amount` DECIMAL(10,2) NOT NULL COMMENT '总金额',
                             `status` VARCHAR(20) NOT NULL COMMENT '订单状态',
                             `remark` VARCHAR(255) COMMENT '备注',
                             `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                             `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                             `is_delete` TINYINT DEFAULT 0 COMMENT '逻辑删除'
);

-- 商品表
CREATE TABLE `item` (
                        `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
                        `name` VARCHAR(100) NOT NULL COMMENT '商品名称',
                        `price` DECIMAL(10,2) NOT NULL COMMENT '价格',
                        `stock` BIGINT NOT NULL COMMENT '库存',
                        `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                        `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
                        `is_delete` TINYINT DEFAULT 0 COMMENT '逻辑删除'
);

-- 订单商品关联表（核心🔥）
CREATE TABLE `trade` (
                         `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '点餐记录ID',
                         `order_id` BIGINT NOT NULL COMMENT '订单ID',
                         `item_id` BIGINT NOT NULL COMMENT '商品ID',
                         `quantity` INT NOT NULL DEFAULT 1 COMMENT '数量',
                         `price` DECIMAL(10,2) NOT NULL COMMENT '下单时价格',

                         `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',

                         FOREIGN KEY (`order_id`) REFERENCES `kfc_order`(`id`),
                         FOREIGN KEY (`item_id`) REFERENCES `item`(`id`)
);


INSERT INTO `item` (`name`, `price`, `stock`) VALUES
                                                  ('香辣鸡腿堡', 18.50, 100),
                                                  ('新奥尔良鸡腿堡', 19.00, 100),
                                                  ('深海鳕鱼堡', 20.00, 80),
                                                  ('劲脆鸡腿', 15.00, 120),
                                                  ('黄金鸡块（6块）', 12.00, 150),
                                                  ('薯条（中）', 10.00, 200),
                                                  ('薯条（大）', 13.00, 150),
                                                  ('可乐（中）', 8.00, 200),
                                                  ('可乐（大）', 10.00, 180),
                                                  ('橙汁', 9.00, 100),
                                                  ('香辣鸡翅（2块）', 11.00, 120),
                                                  ('蛋挞', 7.50, 100),
                                                  ('老北京鸡肉卷', 16.00, 90),
                                                  ('牛肉汉堡', 22.00, 80),
                                                  ('咖啡', 12.00, 60);