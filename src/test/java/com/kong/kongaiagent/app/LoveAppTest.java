package com.kong.kongaiagent.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class LoveAppTest {

    @Resource
    private LoveApp loveApp;

    @Test
    void doChat() {

        String chatId = UUID.randomUUID().toString();
        // 第一轮
        String message = "你好，我是金刚";
        String answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
        // 第二轮
        message = "我想让哥吉拉爱上我";
        answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
        // 第三轮
        message = "我觉得我们之间的过节没办法消除，记忆太深刻";
        answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
        // 第四轮
        message = "我突然失忆了，我想要追求谁来着？？？";
        answer = loveApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
    }

    @Test
    void doChatWithReport() {

        String chatId = UUID.randomUUID().toString();

        String message = "你好，我是金刚, 我想让另一半(阿梅)更爱我, 但我不知道该怎么做";
        LoveApp.LoveReport loveReport = loveApp.doChatWithReport(message, chatId);
        Assertions.assertNotNull(loveReport);
    }

    @Test
    void doChatWithRag() {
        String chatId = UUID.randomUUID().toString();
        String message = "已经结婚，我另一半好像爱上了另一个人，这个人是在网上认识的，他们有共同的兴趣爱好，平常会一起聊天，谈论价值观之类的话题，我感觉我逐渐被冷落，该怎么办";
        String answer =  loveApp.doChatWithRag(message, chatId);
        Assertions.assertNotNull(answer);
    }

}