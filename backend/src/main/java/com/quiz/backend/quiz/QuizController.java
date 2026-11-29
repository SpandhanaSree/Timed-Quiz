
package com.quiz.backend.quiz;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
@CrossOrigin(origins = {
        "http://localhost:5173",
        "https://time-quiz-zeta.vercel.app"
})
@RestController
@RequestMapping("/api/quiz")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping
    public java.util.List<QuizService.QuizQuestionResponse> getQuiz() {
        return quizService.getRandomQuestions();
    }

    @PostMapping("/submit")
    public QuizService.QuizResult submitQuiz(
            @RequestBody SubmitRequest request) {

        if (request == null || request.answers() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Answers are required"
            );
        }

        Set<Integer> validIds = quizService.getCurrentQuestionIds();

        for (Map.Entry<Integer, Integer> entry :
                request.answers().entrySet()) {

            Integer id = entry.getKey();
            Integer index = entry.getValue();

            if (id == null || !validIds.contains(id)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Unknown question ID"
                );
            }

            if (index == null || index < 0 || index > 3) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid option index"
                );
            }
        }

        return quizService.gradeAnswers(request.answers());
    }

    public record SubmitRequest(Map<Integer, Integer> answers) {}
}
