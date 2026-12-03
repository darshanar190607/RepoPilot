package com.repomind.backend.dto;

/**
 * Interview question and model answer tailored to the analyzed repository.
 */
public record InterviewQuestionDTO(
        String question,
        String answer,
        String difficulty
) {
}
