package com.zhang.base.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.*;

@Configuration
public class RabbitMqConfig {
    public static final String TEST_QUEUE_NAME = "test_queue";

    // 声明队列
    @Bean
    public Queue testQueue() {
        return new Queue(TEST_QUEUE_NAME, true, false, false, null);
    }

    // 1. 声明交换机
    public static final String DIRECT_EXCHANGE_NAME = "direct_exchange";
    // 2. 声明两个队列
    public static final String DIRECT_QUEUE_1 = "direct_queue_1";
    public static final String DIRECT_QUEUE_2 = "direct_queue_2";
    // 3. 声明路由键
    public static final String ROUTING_KEY_1 = "user.add";
    public static final String ROUTING_KEY_2 = "user.update";

    // ========== 修改业务 ==========
    public static final String USER_UPDATE_EXCHANGE = "user_update_exchange";
    public static final String USER_UPDATE_QUEUE = "user_update_queue";
    public static final String USER_UPDATE_ROUTING_KEY = "user.update";

    // 工作队列名称（生产者和消费者共用）
    public static final String WORK_QUEUE_NAME = "test_work_queue";


    public RabbitMqConfig() {
        System.out.println("===== UserRabbitMqConfig 配置类已加载 =====");
    }

    // 声明工作队列（持久化，避免RabbitMQ重启后队列丢失）
    @Bean
    public Queue workQueue() {
        return QueueBuilder.durable(WORK_QUEUE_NAME).build();
    }

    // 创建直连交换机（持久化）
    @Bean
    public DirectExchange directExchange() {
        return ExchangeBuilder.directExchange(DIRECT_EXCHANGE_NAME)
                .durable(true) // 持久化，交换机重启后不丢失
                .build();
    }

    // 创建队列1
    @Bean
    public Queue directQueue1() {
        return QueueBuilder.durable(DIRECT_QUEUE_1).build();
    }

    // 创建队列2
    @Bean
    public Queue directQueue2() {
        return QueueBuilder.durable(DIRECT_QUEUE_2).build();
    }

    // -------------------------- 修改业务配置 --------------------------
    @Bean
    public DirectExchange userUpdateExchange() {
        return ExchangeBuilder.directExchange(USER_UPDATE_EXCHANGE)
                .durable(true)
                .build();
    }

    @Bean
    public Queue userUpdateQueue() {
        return QueueBuilder.durable(USER_UPDATE_QUEUE)
                .build();
    }

    @Bean
    public Binding userUpdateBinding(Queue userUpdateQueue, DirectExchange userUpdateExchange) {
        return BindingBuilder.bind(userUpdateQueue)
                .to(userUpdateExchange)
                .with(USER_UPDATE_ROUTING_KEY);
    }

    // 绑定队列1到交换机，指定路由键1
    @Bean
    public Binding bindingQueue1ToDirectExchange(Queue directQueue1, DirectExchange directExchange) {
        return BindingBuilder.bind(directQueue1)
                .to(directExchange)
                .with(ROUTING_KEY_1);
    }

    // 绑定队列2到交换机，指定路由键2
    @Bean
    public Binding bindingQueue2ToDirectExchange(Queue directQueue2, DirectExchange directExchange) {
        return BindingBuilder.bind(directQueue2)
                .to(directExchange)
                .with(ROUTING_KEY_2);
    }

    // 直接创建 JSON 转换器，默认信任项目内的包
    /*@Bean
    public Jackson2JsonMessageConverter jackson2JsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, Jackson2JsonMessageConverter converter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(converter);
        return rabbitTemplate;
    }*/

    // 自定义公平分发容器工厂（设置 prefetch=1）
    @Bean(name = "fairWorkQueueContainerFactory")
    public SimpleRabbitListenerContainerFactory fairWorkQueueContainerFactory(ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setPrefetchCount(1); // 核心配置：每次预取1条消息，实现公平分发
        factory.setConcurrentConsumers(1); // 单线程消费（可选，默认也是1）
        factory.setMaxConcurrentConsumers(1); // 最大并发数（可选）
        return factory;
    }
}