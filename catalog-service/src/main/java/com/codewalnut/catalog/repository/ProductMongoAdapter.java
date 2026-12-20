package com.codewalnut.catalog.repository;

import com.codewalnut.catalog.dto.ProductDto;
import com.codewalnut.catalog.dto.SearchResponse;
import com.codewalnut.catalog.entity.Category;
import com.codewalnut.catalog.entity.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class ProductMongoAdapter {

  private final MongoTemplate mongo;

  public SearchResponse search(
    String prefix,
    Category category,
    int page,
    int size,
    boolean active
  ) {
    Criteria criteria = Criteria.where("active").is(active);
    if (!prefix.isEmpty()) criteria = criteria
      .and("nameKey")
      .regex("^" + literalPrefix(prefix));
    if (category != null) criteria = criteria.and("category").is(category);
    Query filter = Query.query(criteria);
    long total = mongo.count(filter, Product.class);
    Query paged = Query.of(filter)
      .with(Sort.by("nameKey", "_id"))
      .skip((long) page * size)
      .limit(size);
    return new SearchResponse(
      mongo.find(paged, Product.class).stream().map(ProductDto::from).toList(),
      page,
      size,
      total,
      (total + size - 1) / size
    );
  }

  static String literalPrefix(String value) {
    StringBuilder escaped = new StringBuilder();
    for (char c : value.toCharArray()) {
      if ("\\.^$|?*+()[]{}".indexOf(c) >= 0) escaped.append('\\');
      escaped.append(c);
    }
    return escaped.toString();
  }

  public boolean setVisibility(String id, boolean active) {
    return (
      mongo
        .updateFirst(
          Query.query(Criteria.where("_id").is(id)),
          new Update().set("active", active),
          Product.class
        )
        .getMatchedCount() >
      0
    );
  }
}
