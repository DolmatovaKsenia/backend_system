package com.example.validator.Repository;

import com.example.validator.Model.EventConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface EventConfigRepository extends JpaRepository<EventConfig, Long> {
}
