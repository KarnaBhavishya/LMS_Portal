package com.lms.portal.dto;

import java.util.List;

public class QuizSubmissionRequest {
    private List<Answer> answers;

    public QuizSubmissionRequest() {}

    public List<Answer> getAnswers() { return answers; }
    public void setAnswers(List<Answer> answers) { this.answers = answers; }

    public static class Answer {
        private Long questionId;
        private String selectedOption; // A, B, C, D

        public Answer() {}

        public Answer(Long questionId, String selectedOption) {
            this.questionId = questionId;
            this.selectedOption = selectedOption;
        }

        public Long getQuestionId() { return questionId; }
        public void setQuestionId(Long questionId) { this.questionId = questionId; }

        public String getSelectedOption() { return selectedOption; }
        public void setSelectedOption(String selectedOption) { this.selectedOption = selectedOption; }
    }
}
