package org.example.quiz2;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class SolvedQuiz {
    @Id
    @GeneratedValue
    private String id;
    private LocalDateTime completedAt;
    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "quiz_user_id")
    private QuizUser quizUser;
    @ManyToOne
    @JoinColumn(name = "quiz_id")
    private Quiz quiz;

    public SolvedQuiz(LocalDateTime completedAt, QuizUser quizUser, Quiz quiz) {
        this.completedAt = completedAt;
        this.quizUser = quizUser;
        this.quiz = quiz;
    }

    public SolvedQuiz() {

    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public void setQuiz(Quiz quiz) {
        this.quiz = quiz;
    }

    public QuizUser getQuizUser() {
        return quizUser;
    }

    public void setQuizUser(QuizUser quizUser) {
        this.quizUser = quizUser;
    }
}
