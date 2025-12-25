package com.zhang.base.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhang.base.entity.doc.Test;
import com.zhang.base.producer.FanoutProducer;
import com.zhang.base.producer.PersistenceProducer;
import com.zhang.base.producer.RabbitMqProducer;
import com.zhang.base.producer.TopicProducer;
import com.zhang.base.service.TestService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 *
 * 基础测试应用
 *
 * @author zhangxianshuai
 * @since 2025/12/24 13:48
 */
@RestController
@RequestMapping("/base/test")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "测试接口", description = "测试查询，新增，删除等操作")
public class RabbitMQController {

    private final TestService testService;

    private final RabbitMqProducer rabbitMqProducer;

    private final FanoutProducer fanoutProducer;

    private final TopicProducer topicProducer;

    private final PersistenceProducer persistenceProducer;



    @GetMapping
    public Object test() {
        LambdaQueryWrapper<Test> queryWrapper = new LambdaQueryWrapper<>();
        return testService.getOne(queryWrapper);
    }

    /**
     * 发送消息到 RabbitMQ 测试队列
     * @param message 消息内容
     * @return 发送结果
     */
    @GetMapping("/sendMessage")
    public String sendMessage(@RequestParam(defaultValue = "Hello Spring Boot 3.5.9 + RabbitMQ!") String message) {
        //rabbitMqProducer.sendTestMessage(message);
        Test test = new Test();
        test.setStoreId("123456");
        rabbitMqProducer.sendUserMessage(test);

        return "消息已发送：" + message;
    }

    // 修改数据
    @PutMapping("/updateUser")
    public String updateUser(@RequestBody Test user) {
        rabbitMqProducer.sendUserUpdateMessage(user);
        return "修改用户请求已处理";
    }

    // 测试轮询分发和公平分发
    @GetMapping("/testRoundRobinDispatch")
    public void testRoundRobinDispatch() {
        // 发送10条测试消息
        rabbitMqProducer.sendWorkMessages(10);
        // 休眠30秒，确保消费者有足够时间处理消息
        try {
            Thread.sleep(30000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    // 测试发布/订阅模式（广播效果）
    @GetMapping("/testFanoutPublishSubscribe")
    public void testFanoutPublishSubscribe() {
        // 发送3条测试消息，验证广播效果
        for (int i = 1; i <= 3; i++) {
            String message = "Fanout广播测试消息 - " + i;
            fanoutProducer.sendFanoutMessage(message);
            // 休眠1秒，便于观察日志顺序
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // 休眠5秒，确保消费者有足够时间处理所有消息
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    // 核心验证：发送 user.update 消息，验证仅队列2能接收
    @GetMapping("/testTopicRoute_UserUpdate")
    public void testTopicRoute_UserUpdate() {
        // 路由键：user.update（用户修改）
        //String routingKey = "user.update";
        //String routingKey = "user.add";
        String routingKey = "user.update.info";
        String message = "Topic路由测试消息 - 用户修改操作";

        // 发送消息
        topicProducer.sendTopicMessage(routingKey, message);

        // 休眠5秒，确保消费者有足够时间处理消息
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    // 发送所有测试消息（让消息积压在队列中）测试消息持久化
    @GetMapping("/sendAllTestMessages")
    public void sendAllTestMessages() {
        // 场景1：持久化队列 + 持久化消息
        persistenceProducer.sendPersistentMsgToPersistentQueue();
        // 场景2：持久化队列 + 非持久化消息
        persistenceProducer.sendNonPersistentMsgToPersistentQueue();
        // 场景3：非持久化队列 + 持久化消息
        persistenceProducer.sendPersistentMsgToNonPersistentQueue();

        // 休眠3秒，确保消息成功入队
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}
