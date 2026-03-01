package org.example.quiz2;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

public interface SolvedQuizRepository extends
        CrudRepository<SolvedQuiz, String>,
        PagingAndSortingRepository<SolvedQuiz, String>
{
    Page<SolvedQuiz> findAllByQuizUser(QuizUser quizUser, Pageable pageable);
}
