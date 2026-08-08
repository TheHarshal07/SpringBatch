package com.example.SpringBatch.repository;

import com.example.SpringBatch.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;


public interface PersonRepository extends JpaRepository<Person, Long> {
}
