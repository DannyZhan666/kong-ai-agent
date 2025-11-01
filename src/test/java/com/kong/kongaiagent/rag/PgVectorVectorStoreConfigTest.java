package com.kong.kongaiagent.rag;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class PgVectorVectorStoreConfigTest {

    @Resource
    VectorStore pgVectorVectorStore;

    @Test
    void test() {
        List<Document> documents = List.of(
                new Document("金刚大电影和哥吉拉电影的票房不相上下，在2025年都创下了票房新高", Map.of("meta1", "meta1")),
                new Document("金刚大电影先出的，哥吉拉是下半年才出的"),
                new Document("金刚经是佛教的一部经典", Map.of("meta2", "meta2")));
        // 添加文档
        pgVectorVectorStore.add(documents);
        // 相似度查询
        List<Document> results = pgVectorVectorStore.similaritySearch(SearchRequest.builder().query("哥吉拉电影火吗？我想去看").topK(5).build());
        Assertions.assertNotNull(results);
    }
}
