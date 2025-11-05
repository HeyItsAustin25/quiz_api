package com.cooksys.quiz_api.controllers;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.cooksys.quiz_api.dtos.*;
import com.cooksys.quiz_api.services.QuizService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/quiz")
public class QuizController {

    private final QuizService quizService;

    // GET /quiz
    @GetMapping
    public List<QuizResponseDto> getAllQuizzes() {
        return quizService.getAllQuizzes();
    }

    // POST /quiz
    @PostMapping
    public QuizResponseDto createQuiz(@RequestBody QuizRequestDto quizRequestDto) {
        return quizService.createQuiz(quizRequestDto);
    }

    // DELETE /quiz/{name}
    @DeleteMapping("/{name}")
    public QuizResponseDto deleteQuiz(@PathVariable String name) {
        return quizService.deleteQuiz(name);
    }

    // PATCH /quiz/{name}/rename/{newName}
    @PatchMapping("/{name}/rename/{newName}")
    public QuizResponseDto renameQuiz(@PathVariable String name, @PathVariable String newName) {
        return quizService.renameQuiz(name, newName);
    }

    // GET /quiz/{name}/random
    @GetMapping("/{name}/random")
    public QuestionResponseDto getRandomQuestion(@PathVariable String name) {
        return quizService.getRandomQuestion(name);
    }

    // PATCH /quiz/{name}/add
    @PatchMapping("/{name}/add")
    public QuizResponseDto addQuestionToQuiz(@PathVariable String name, @RequestBody QuestionRequestDto questionRequestDto) {
        return quizService.addQuestionToQuiz(name, questionRequestDto);
    }

    // DELETE /quiz/{name}/delete/{questionId}
    @DeleteMapping("/{name}/delete/{questionId}")
    public QuestionResponseDto deleteQuestionFromQuiz(@PathVariable String name, @PathVariable Long questionId) {
        return quizService.deleteQuestionFromQuiz(name, questionId);
    }
}
