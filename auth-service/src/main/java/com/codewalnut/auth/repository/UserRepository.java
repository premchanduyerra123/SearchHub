package com.codewalnut.auth.repository;

import com.codewalnut.auth.entity.User;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UserRepository extends MongoRepository<User, String> {}
