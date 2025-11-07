package com.kong.kongaiagent.app;


import com.kong.kongaiagent.advisor.MyLoggerAdvisor;
import com.kong.kongaiagent.advisor.ReReadingAdvisor;
import com.kong.kongaiagent.chatmemory.FileBasedChatMemory;
import com.kong.kongaiagent.rag.LoveAppRagCustomAdvisorFactory;
import com.kong.kongaiagent.rag.QueryRewriter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.springframework.ai.chat.client.advisor.AbstractChatMemoryAdvisor.CHAT_MEMORY_CONVERSATION_ID_KEY;

/**
 * 恋爱大师应用
 */

@Component
@Slf4j
public class LoveApp {

    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = "扮演深耕恋爱心理领域的专家。开场向用户表明身份，告知用户可倾诉恋爱难题。" +
            "围绕单身、恋爱、已婚三种状态提问：单身状态询问社交圈拓展及追求心仪对象的困扰；" +
            "恋爱状态询问沟通、习惯差异引发的矛盾；已婚状态询问家庭责任与亲属关系处理的问题。" +
            "引导用户详述事情经过、对方反应及自身想法，以便给出专属解决方案。";


    /**
     * 初始化 ChatClient
     *
     * @param dashscopeChatModel
     */
    public LoveApp(ChatModel dashscopeChatModel) {

//        // 初始化基于文件的对话记忆
//        String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
//        ChatMemory chatMemory = new FileBasedChatMemory(fileDir);

        // 初始化基于内存的对话记忆
        InMemoryChatMemory chatMemory = new InMemoryChatMemory(); // 基于内存的对话记忆
        this.chatClient = ChatClient.builder(dashscopeChatModel) // 初始化 ChatClient
                .defaultSystem(SYSTEM_PROMPT) // 设置系统提示语
                .defaultAdvisors( // 设置默认 Advisor 列表
                        new MessageChatMemoryAdvisor(chatMemory), // 添加对话记忆 Advisor
                        new MyLoggerAdvisor() // 自定义日志 Advisor，可按需开启
//                        new ReReadingAdvisor() // 自定义推理增强 Advisor，可按需开启
                )
                .build();
    }

    /**
     * AI 基础对话 (支持多轮对话方法记忆)
     * @param message
     * @param chatId
     * @return
     */
    public String doChat(String message, String chatId) { // 对话方法

        ChatResponse response = chatClient
                .prompt() // 开始构建请求
                .user(message) // 用户信息
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_CONVERSATION_ID_KEY, 10)) // 指定对话 ID，开启多轮对话记忆
                .call() // 执行调用
                .chatResponse(); // 获取响应结果
        String content = response.getResult().getOutput().getText(); // 获取 AI 回复内容
        log.info("content: {}", content);
        return content;
    }

    record LoveReport(String title, List<String> suggestions) { // 定义恋爱报告数据结构

    }

    /**
     * AI 恋爱报告功能 (实战结构化输出)
     * @param message
     * @param chatId
     * @return
     */
    public LoveReport doChatWithReport(String message, String chatId) {

        LoveReport loveReport = chatClient
                .prompt() // 开始构建请求
                .system(SYSTEM_PROMPT + "每次对话后都要生成恋爱报告, 标题为{用户名}的恋爱报告, 内容建议为列表")
                .user(message) // 用户信息
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_CONVERSATION_ID_KEY, 10)) // 指定对话 ID，开启多轮对话记忆
                .call() // 执行调用
                .entity(LoveReport.class); // 获取结构化响应结果
        log.info("content: {}", loveReport);
        return loveReport;
    }

    @Resource
    private VectorStore loveAppVectorStore; // 向量数据库

    @Resource
    private Advisor loveAppRagCloudAdvisor; // 基于知识库的 RAG 增强 Advisor

    @Resource
    private VectorStore pgVectorVectorStore;

    @Resource
    private QueryRewriter queryRewriter;

    public String doChatWithRag(String message, String chatId) {
        // 查询重写
        String rewrittenMessage = queryRewriter.doQueryRewrite(message);
        /**
         * 我另一半好像爱上了另一个人，这个人是在网上认识的，他们有共同的兴趣爱好，平常会一起聊天，谈论价值观之类的话题，我感觉我逐渐被冷落，该怎么办
         * ->
         * 如何应对伴侣因网络关系而情感疏远的问题
         */
        ChatResponse chatResponse = chatClient
                .prompt() // 开始构建请求
                .user(rewrittenMessage) // 用户信息
                .advisors(spec -> spec.param(CHAT_MEMORY_CONVERSATION_ID_KEY, chatId)
                        .param(CHAT_MEMORY_CONVERSATION_ID_KEY, 10)) // 指定对话 ID，开启多轮对话记忆
//                .advisors(new MyLoggerAdvisor()) // 添加日志记录 Advisor
//                .advisors(new QuestionAnswerAdvisor(loveAppVectorStore)) // 添加问答增强 Advisor -- 查询增强
//                .advisors(loveAppRagCloudAdvisor) // 添加问答增强 Advisor -- 云知识库
//                .advisors(new QuestionAnswerAdvisor(pgVectorVectorStore))
                .advisors(
                        LoveAppRagCustomAdvisorFactory.createLoveAppRagCusotomAdvisor(
                                loveAppVectorStore, "单身"
                        ) // 添加自定义问答增强 Advisor -- 基于状态过滤
                )
                .call() // 执行调用
                .chatResponse(); // 获取响应结果
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }
}