package com.insight.base.auth.common.client;

import com.insight.utils.pojo.user.User;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * @author 宣炳刚
 * @date 2019-09-03
 * @remark RabbitMQ客户端
 */
@Component
public class RabbitClient {
    private final RabbitTemplate template;

    /**
     * 构造函数
     *
     * @param template 模板
     */
    public RabbitClient(RabbitTemplate template) {
        this.template = template;
    }

    /**
     * 发送用户数据到队列
     *
     * @param data        用户DTO
     * @param correlation 关联数据
     */
    public void addUser(User data, CorrelationData correlation) {
        template.convertAndSend("amq.topic", "auth.addUser", data, correlation);
    }
}
