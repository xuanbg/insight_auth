package com.insight.base.auth.common.client;

import com.insight.utils.common.ContextHolder;
import com.insight.utils.pojo.user.User;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * @author 宣炳刚
 * @date 2019-09-03
 * @remark RabbitMQ客户端
 */
@Component
public class RabbitClient {
    private final RabbitTemplate TEMPLATE = ContextHolder.getContext().getBean(RabbitTemplate.class);

    /**
     * 发送用户数据到队列
     *
     * @param data 用户DTO
     */
    public void addUser(User data) {
        TEMPLATE.convertAndSend("amq.topic", "auth.addUser", data);
    }
}
