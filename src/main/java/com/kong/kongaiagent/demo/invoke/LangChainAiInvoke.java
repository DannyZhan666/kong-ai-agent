package com.kong.kongaiagent.demo.invoke;

import com.kong.kongaiagent.demo.invoke.TestApiKey;
import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.model.chat.ChatLanguageModel;

public class LangChainAiInvoke {

    public static void main(String[] args) {
        ChatLanguageModel qwenModel = QwenChatModel.builder()
                .apiKey(TestApiKey.API_KEY)
                .modelName("qwen-max")
                .build();
        String answer = qwenModel.chat("你好，我是金刚，你有看到哥吉拉吗？我跟他的第四回合还没开始呢！！！");
        System.out.println(answer);
    }
}
