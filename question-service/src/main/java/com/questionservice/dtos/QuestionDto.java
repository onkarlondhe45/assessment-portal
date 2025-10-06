package com.questionservice.dtos;

import java.util.List;

import com.questionservice.entity.QuestionOption;
import com.questionservice.entity.QuestionTags;
import com.questionservice.enums.DifficultyLevel;
import com.questionservice.enums.ExperienceLevel;
import com.questionservice.enums.QuestionType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class QuestionDto {

	private String title;

	private QuestionType type;

	private DifficultyLevel difficultyLevel;

	private ExperienceLevel experienceLevel;

	private String domain;

	private String industry;

	private String role;

	private String explanation;

	private List<QuestionOption> options;

	private List<QuestionTags> tags;
}
