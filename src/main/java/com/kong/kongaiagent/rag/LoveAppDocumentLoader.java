package com.kong.kongaiagent.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


/**
 * 恋爱大师应用文档加载器  -- 文档读取
 */
@Component
@Slf4j
public class LoveAppDocumentLoader {

    private final ResourcePatternResolver resourcePatternResolver; // 资源模式解析器

    LoveAppDocumentLoader(ResourcePatternResolver resourcePatternResolver) { // 构造函数注入资源模式解析器
        this.resourcePatternResolver = resourcePatternResolver;
    }

    public List<Document> loadMarkdowns() { // 加载多篇 Markdown 文档

        List<Document> allDocuments = new ArrayList<>(); // 存储所有文档的列表
        try { // 尝试加载资源
            Resource[] resources = resourcePatternResolver.getResources("classpath*:document/*.md"); // 获取所有 Markdown 资源
            for (Resource resource : resources) { // 遍历每个资源

                String fileName = resource.getFilename(); // 获取文件名
                // 提取文档导数第 3 和第 2 个字作为标签
                String status = fileName.substring(fileName.length() - 6, fileName.length() - 4); // 提取状态标签
                MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder() // 构建 Markdown 文档读取器配置
                        .withHorizontalRuleCreateDocument(true) // 水平线创建新文档
                        .withIncludeCodeBlock(false) // 不包含代码块
                        .withIncludeBlockquote(false) // 不包含引用块
                        .withAdditionalMetadata("filename", fileName) // 添加文件名元数据
                        .withAdditionalMetadata("status", status) // 添加状态元数据
                        .build(); // 构建配置对象
                MarkdownDocumentReader reader = new MarkdownDocumentReader(resource, config); // 创建 Markdown 文档读取器
                allDocuments.addAll(reader.get()); // 获取文档并添加到列表
            }
        } catch (IOException e) {
            log.error("Markdown 文件加载失败", e);
        }
        return allDocuments;
    }
}
