package com.kong.kongaiagent;

import com.kong.kongaiagent.rag.PgVectorVectorStoreConfig;
import org.springframework.ai.autoconfigure.vectorstore.pgvector.PgVectorStoreAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(exclude = PgVectorStoreAutoConfiguration.class)
public class KongAiAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(KongAiAgentApplication.class, args);
    }

}
