package com.cooksys.quiz_api.repositories;

import com.cooksys.quiz_api.entities.Question;
import com.cooksys.quiz_api.entities.Quiz;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    
    List<Question> findAllByQuizAndDeletedFalse(Quiz quiz);

    
    Optional<Question> findByIdAndDeletedFalse(Long id);
}
