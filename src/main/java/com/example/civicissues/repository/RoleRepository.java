package com.example.civicissues.repository;

import com.example.civicissues.model.ERole;
import com.example.civicissues.model.Role;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface RoleRepository extends MongoRepository<Role, String> {
    Optional<Role> findByName(ERole name);
}
