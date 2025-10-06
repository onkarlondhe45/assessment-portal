package com.questionservice.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.questionservice.enums.DifficultyLevel;
import com.questionservice.enums.ExperienceLevel;
import com.questionservice.enums.QuestionType;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
public class Question {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long questionId;

	@Column(columnDefinition = "TEXT", nullable = false)
	private String title;

	@Enumerated(EnumType.STRING)
	private QuestionType type;

	@Enumerated(EnumType.STRING)
	private DifficultyLevel difficultyLevel;

	@Enumerated(EnumType.STRING)
	private ExperienceLevel experienceLevel;

	private String domain;

	private String industry;

	private String role;

	@Column(columnDefinition = "TEXT")
	private String explanation;

	@OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<QuestionOption> options = new ArrayList<>();

	@OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<QuestionTags> tags = new ArrayList<>();

	// audit field
	@CreationTimestamp
	@Column(updatable = false)
	private LocalDateTime createdAt;

	@UpdateTimestamp
	private LocalDateTime updatedAt;
}
