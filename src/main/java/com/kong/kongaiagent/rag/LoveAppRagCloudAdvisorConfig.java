package com.kong.kongaiagent.rag;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetrievalAdvisor;
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetriever;
import com.alibaba.cloud.ai.dashscope.rag.DashScopeDocumentRetrieverOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

/**
 * 自定义基于阿里云知识库服务的 RAG 增强顾问 -- SpringAI+云知识库
 */

@Component
@Slf4j
public class LoveAppRagCloudAdvisorConfig {

    @Value("${spring.ai.dashscope.api-key}") // 从配置文件中获取 DashScope API Key
    private String dashscopeApiKey;

    @Bean
    public Advisor loveAppRagCloudAdvisor() { // 定义 RAG 增强 Advisor Bean
        DashScopeApi dashScopeApi = new DashScopeApi(dashscopeApiKey); // 初始化 DashScope API 客户端
        final String KNOWLEDGE_INDEX = "恋爱大师（kong-ai-agent）"; // 知识库索引名称
        DashScopeDocumentRetriever documentRetriever = new DashScopeDocumentRetriever(dashScopeApi, // 创建文档检索器
                DashScopeDocumentRetrieverOptions.builder() // 构建检索器选项
                        .withIndexName(KNOWLEDGE_INDEX) // 设置索引名称
                        .build()); // 构建选项对象
        return RetrievalAugmentationAdvisor.builder() // 构建 RAG 增强 Advisor
                .documentRetriever(documentRetriever) // 设置文档检索器
                .build(); // 构建 Advisor 对象
    }
}
