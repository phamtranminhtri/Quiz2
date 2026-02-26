package org.example.quiz2;

import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface QuizUserRepository extends CrudRepository<QuizUser, Long> {
    Optional<QuizUser> findQuizUserByEmail(String email);
}
