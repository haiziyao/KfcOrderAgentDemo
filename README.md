# KFCAgent

> [!WARNING]
> 这是一个**半成品项目**，目前更接近“课程/练手阶段的原型验证”，不是可直接上线、可直接商用、也不是已经整理完毕的完整作品。
> 
> 当前仓库里仍然存在明显的未完成痕迹，包括但不限于：
> - 接口设计和路由不统一，部分接口还比较粗糙
> - AI 点餐流程只做了基础串联，缺少完整业务闭环
> - 缺少测试、缺少部署说明、缺少前端页面
>
> 如果你是从 GitHub 看到这个项目，请把它理解成一个“正在开发中的 KFC 点餐 Agent 后端实验项目”，不要把它当成最终完成版。

## 项目简介

`KFCAgent` 是一个基于 `Spring Boot 3`、`MyBatis-Plus`、`Spring AI`、`Redis`、`MySQL` 构建的后端原型项目，目标是做一个带有 AI 问答能力的 KFC 点餐助手。

目前代码已经覆盖了几个基础方向：

- 商品库存查询
- 订单与交易记录落库
- 基于 Redis 的聊天记忆
- 基于 CSV + Redis Vector Store 的简单 RAG 问答
- 通过 Spring AI Tool 调用库存查询、下单等工具方法

换句话说，这个项目的核心想法已经写出来了，但距离“完整、稳定、可演示、可维护”的版本还有不少工作。

## 现在已经有的内容

### 1. 基础业务模块

- `item`：商品信息与库存查询
- `kfc_order`：订单主表
- `trade`：订单商品关联记录

数据库初始化 SQL 在：

- [src/main/resources/db.sql](/E:/JAVA/KFCAgent/src/main/resources/db.sql)

### 2. AI 问答与 Agent 能力

AI 相关代码主要在：

- [src/main/java/com/hzy/ai/controller/AIOrderController.java](/E:/JAVA/KFCAgent/src/main/java/com/hzy/ai/controller/AIOrderController.java)
- [src/main/java/com/hzy/ai/tools/ItemTools.java](/E:/JAVA/KFCAgent/src/main/java/com/hzy/ai/tools/ItemTools.java)
- [src/main/java/com/hzy/ai/memory/RedisChatMemoryRepository.java](/E:/JAVA/KFCAgent/src/main/java/com/hzy/ai/memory/RedisChatMemoryRepository.java)

目前实现了这些思路：

- 通过 `/ai/import` 将 `QA.csv` 导入向量库
- 通过 `/ai/ask` 和 `/ai/ask-flux` 进行问答
- 给模型注册工具，让模型可以查询库存、获取商品 id、尝试下单
- 用 Redis 保存多轮对话上下文

### 3. 示例数据

项目内包含两份 CSV 资源：

- [src/main/resources/menu.csv](/E:/JAVA/KFCAgent/src/main/resources/menu.csv)
- [src/main/resources/QA.csv](/E:/JAVA/KFCAgent/src/main/resources/QA.csv)

它们分别用于菜单信息和问答知识库的原型演示。

## 技术栈

- Java 17
- Spring Boot 3.4.0
- MyBatis-Plus
- MySQL
- Redis
- Spring AI
- Zhipu AI
- Redis Vector Store
- Apache Commons CSV
- Lombok

依赖定义见：

- [pom.xml](/E:/JAVA/KFCAgent/pom.xml)

## 当前接口概览

### 商品接口

- `GET /item/store/{id}`：查询某个商品库存

代码位置：

- [src/main/java/com/hzy/controller/ItemController.java](/E:/JAVA/KFCAgent/src/main/java/com/hzy/controller/ItemController.java)

### 订单接口

- `POST /make`：创建订单

代码位置：

- [src/main/java/com/hzy/controller/KfcOrderController.java](/E:/JAVA/KFCAgent/src/main/java/com/hzy/controller/KfcOrderController.java)

这里也能看出项目还没整理完：控制器注解和路由写法仍然比较原型化，后续需要重构。

### AI 接口

- `GET /ai/import`：导入 QA 知识到向量库
- `GET /ai/ask`：普通问答
- `GET /ai/ask-flux`：流式输出问答

## 项目结构

```text
src/main/java/com/hzy
├─ ai
│  ├─ controller
│  ├─ memory
│  └─ tools
├─ controller
├─ entity
├─ mapper
├─ service
├─ result
└─ utils

src/main/resources
├─ application.yaml
├─ db.sql
├─ menu.csv
└─ QA.csv
```

## 为什么说它还是半成品

从当前仓库代码看，这个项目至少还有这些明显问题：

1. 业务闭环不完整  
   AI 虽然能调用下单工具，但库存扣减、订单校验、事务控制、异常补偿这些都没有真正做完整。

2. 工程化不足  
   目前没有单元测试、集成测试、Docker 化、CI 配置，也没有正式的环境隔离方案。

3. 安全性不合格  
   `application.yaml` 中存在开发期数据库、Redis、AI Key 直写的情况。上传 GitHub 前必须先清理、替换为环境变量或示例配置。

4. 编码与数据质量问题  
   多处文件出现中文乱码痕迹，说明项目在字符集处理上还没有完全整理好。

5. 接口与代码风格尚未统一  
   一部分代码是标准 REST 风格，一部分更像测试期快速拼接出来的原型接口。

6. 没有前端  
   目前基本是纯后端原型，适合联调和实验，不适合作为完整产品展示。

## 本地运行

如果只是本地继续开发，大致流程如下：

1. 准备 `Java 17`
2. 准备 `MySQL` 和 `Redis`
3. 执行 [src/main/resources/db.sql](/E:/JAVA/KFCAgent/src/main/resources/db.sql) 初始化数据库
4. 修改 [src/main/resources/application.yaml](/E:/JAVA/KFCAgent/src/main/resources/application.yaml) 为你自己的本地配置
5. 运行主类 [src/main/java/com/hzy/KFCApplication.java](/E:/JAVA/KFCAgent/src/main/java/com/hzy/KFCApplication.java)

启动后可先测试：

- `/item/store/{id}`
- `/ai/import`
- `/ai/ask?question=xxx&conversationID=demo`
