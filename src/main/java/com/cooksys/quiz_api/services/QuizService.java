package com.cooksys.quiz_api.services;

import java.util.List;

import com.cooksys.quiz_api.dtos.*;

public interface QuizService {

    
    List<QuizResponseDto> getAllQuizzes();

    
    QuizResponseDto createQuiz(QuizRequestDto quizRequestDto);

    
    QuizResponseDto deleteQuiz(String name);

    
    QuizResponseDto renameQuiz(String name, String newName);

    
    QuestionResponseDto getRandomQuestion(String name);

    
    QuizResponseDto addQuestionToQuiz(String name, QuestionRequestDto questionRequestDto);

    
    QuestionResponseDto deleteQuestionFromQuiz(String name, Long questionId);
}
