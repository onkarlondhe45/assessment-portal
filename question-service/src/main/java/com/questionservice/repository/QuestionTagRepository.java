package com.questionservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.questionservice.entity.QuestionTags;

public interface QuestionTagRepository extends JpaRepository<QuestionTags, Long> {

}
