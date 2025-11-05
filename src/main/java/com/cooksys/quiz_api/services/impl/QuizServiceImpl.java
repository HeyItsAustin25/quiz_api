package com.cooksys.quiz_api.services.impl;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.cooksys.quiz_api.dtos.*;
import com.cooksys.quiz_api.entities.*;
import com.cooksys.quiz_api.mappers.*;
import com.cooksys.quiz_api.repositories.*;
import com.cooksys.quiz_api.services.QuizService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class QuizServiceImpl implements QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final AnswerRepository answerRepository;
    private final QuizMapper quizMapper;
    private final QuestionMapper questionMapper;
    private final AnswerMapper answerMapper;

   
    @Override
    public List<QuizResponseDto> getAllQuizzes() {
        return quizMapper.entitiesToDtos(
            quizRepository.findAllByDeletedFalse()
        );
    }

    // POST /quiz
    @Override
    public QuizResponseDto createQuiz(QuizRequestDto quizRequestDto) {
        Optional<Quiz> existingQuizOpt = quizRepository.findByName(quizRequestDto.getName());

        if (existingQuizOpt.isPresent()) {
            Quiz existingQuiz = existingQuizOpt.get();
            if (existingQuiz.isDeleted()) {
                
                existingQuiz.setDeleted(false);
                existingQuiz.setQuestions(List.of());
                quizRepository.save(existingQuiz);
            } else {
                throw new RuntimeException("Quiz with that name already exists.");
            }
        }

        Quiz quiz = quizMapper.dtoToEntity(quizRequestDto);
        quiz.setDeleted(false);
        if (quiz.getQuestions() != null) {
            quiz.getQuestions().forEach(q -> {
                q.setQuiz(quiz);
                q.setDeleted(false);
                if (q.getAnswers() != null) {
                    q.getAnswers().forEach(a -> a.setQuestion(q));
                }
            });
        }

        Quiz savedQuiz = quizRepository.save(quiz);
        return quizMapper.entityToDto(savedQuiz);
    }

    // DELETE /quiz/{name}
    @Override
    public QuizResponseDto deleteQuiz(String name) {
        Quiz quiz = quizRepository.findByName(name)
            .orElseThrow(() -> new RuntimeException("Quiz not found"));
        if (quiz.isDeleted()) {
            throw new RuntimeException("Quiz already deleted");
        }

        quiz.setDeleted(true);
        quiz.getQuestions().forEach(q -> q.setDeleted(true));
        quizRepository.save(quiz);

        return quizMapper.entityToDto(quiz);
    }

    // PATCH /quiz/{name}/rename/{newName}
    @Override
    public QuizResponseDto renameQuiz(String name, String newName) {
        Quiz quiz = quizRepository.findByName(name)
            .orElseThrow(() -> new RuntimeException("Quiz not found"));
        if (quiz.isDeleted()) {
            throw new RuntimeException("Quiz is deleted");
        }

        quiz.setName(newName);
        quizRepository.save(quiz);
        return quizMapper.entityToDto(quiz);
    }

    // GET /quiz/{name}/random
    @Override
    public QuestionResponseDto getRandomQuestion(String name) {
        Quiz quiz = quizRepository.findByName(name)
            .orElseThrow(() -> new RuntimeException("Quiz not found"));
        if (quiz.isDeleted()) {
            throw new RuntimeException("Quiz is deleted");
        }

        List<Question> availableQuestions = quiz.getQuestions().stream()
            .filter(q -> !q.isDeleted())
            .collect(Collectors.toList());

        if (availableQuestions.isEmpty()) {
            throw new RuntimeException("No available questions in quiz");
        }

        Random random = new Random();
        Question randomQuestion = availableQuestions.get(random.nextInt(availableQuestions.size()));
        return questionMapper.entityToDto(randomQuestion);
    }

    // PATCH /quiz/{name}/add
    @Override
    public QuizResponseDto addQuestionToQuiz(String name, QuestionRequestDto questionRequestDto) {
        Quiz quiz = quizRepository.findByName(name)
            .orElseThrow(() -> new RuntimeException("Quiz not found"));
        if (quiz.isDeleted()) {
            throw new RuntimeException("Quiz is deleted");
        }

        Question question = questionMapper.dtoToEntity(questionRequestDto);
        question.setQuiz(quiz);
        question.setDeleted(false);

        if (question.getAnswers() != null) {
            question.getAnswers().forEach(a -> a.setQuestion(question));
        }

        questionRepository.save(question);
        quiz.getQuestions().add(question);
        quizRepository.save(quiz);

        return quizMapper.entityToDto(quiz);
    }

    // DELETE /quiz/{name}/delete/{questionId}
    @Override
    public QuestionResponseDto deleteQuestionFromQuiz(String name, Long questionId) {
        Quiz quiz = quizRepository.findByName(name)
            .orElseThrow(() -> new RuntimeException("Quiz not found"));
        if (quiz.isDeleted()) {
            throw new RuntimeException("Quiz is deleted");
        }

        Question question = questionRepository.findById(questionId)
            .orElseThrow(() -> new RuntimeException("Question not found"));

        if (question.isDeleted()) {
            throw new RuntimeException("Question already deleted");
        }

        question.setDeleted(true);
        questionRepository.save(question);

        return questionMapper.entityToDto(question);
    }
}
