package com.codewalnut.catalog.config;

import com.codewalnut.catalog.entity.Product;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;

@Configuration
public class MongoIndexConfig {

  @Bean
  ApplicationRunner indexes(MongoTemplate mongo) {
    return args -> {
      mongo
        .indexOps(Product.class)
        .ensureIndex(
          new Index()
            .on("active", Sort.Direction.ASC)
            .on("nameKey", Sort.Direction.ASC)
            .on("_id", Sort.Direction.ASC)
        );
      mongo
        .indexOps(Product.class)
        .ensureIndex(
          new Index()
            .on("active", Sort.Direction.ASC)
            .on("category", Sort.Direction.ASC)
            .on("nameKey", Sort.Direction.ASC)
            .on("_id", Sort.Direction.ASC)
        );
    };
  }
}
