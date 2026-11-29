
package com.quiz.backend.quiz;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import java.util.stream.Collectors;

@Service
public class QuizService {

    private final List<QuizQuestion> questions = new ArrayList<>();

    private List<QuizQuestion> currentQuiz = new ArrayList<>();

    public QuizService() {

        questions.add(new QuizQuestion(
                1,
                "Which language is used to build React applications?",
                List.of("Java", "JavaScript", "Python", "C++"),
                1
        ));

        questions.add(new QuizQuestion(
                2,
                "Which keyword declares a constant in JavaScript?",
                List.of("var", "let", "const", "static"),
                2
        ));

        questions.add(new QuizQuestion(
                3,
                "Which method is the entry point of a Java application?",
                List.of("start()", "run()", "main()", "init()"),
                2
        ));

        questions.add(new QuizQuestion(
                4,
                "Which annotation is used to create a REST controller in Spring Boot?",
                List.of("@Service", "@Repository", "@RestController", "@Component"),
                2
        ));

        questions.add(new QuizQuestion(
                5,
                "Which React hook is used to manage component state?",
                List.of("useEffect", "useState", "useRef", "useMemo"),
                1
        ));

        questions.add(new QuizQuestion(
                6,
                "Which collection stores unique elements in Java?",
                List.of("List", "ArrayList", "Set", "Queue"),
                2
        ));

        questions.add(new QuizQuestion(
                7,
                "Which HTTP method is commonly used to retrieve data?",
                List.of("POST", "GET", "PUT", "DELETE"),
                1
        ));

        questions.add(new QuizQuestion(
                8,
                "What does CSS stand for?",
                List.of(
                        "Computer Style Sheets",
                        "Creative Style System",
                        "Cascading Style Sheets",
                        "Colorful Style Sheets"
                ),
                2
        ));
    }

    public List<QuizQuestionResponse> getRandomQuestions() {

        List<QuizQuestion> shuffledQuestions = new ArrayList<>(questions);

        Collections.shuffle(shuffledQuestions);

        currentQuiz = shuffledQuestions.stream()
                .limit(5)
                .toList();

        return currentQuiz.stream()
                .map(question -> new QuizQuestionResponse(
                        question.getId(),
                        question.getQuestion(),
                        question.getOptions()
                ))
                .toList();
    }

    public QuizResult gradeAnswers(Map<Integer, Integer> answers) {

        List<QuestionResult> results = new ArrayList<>();
        int score = 0;

        for (QuizQuestion question : currentQuiz) {

            Integer selectedIndex = answers.get(question.getId());

            boolean correct = selectedIndex != null
                    && selectedIndex == question.getCorrectIndex();

            if (correct) {
                score++;
            }

            results.add(new QuestionResult(
                    question.getId(),
                    correct,
                    question.getCorrectIndex()
            ));
        }

        return new QuizResult(score, currentQuiz.size(), results);
    }

    public record QuizQuestionResponse(
            int id,
            String question,
            List<String> options
    ) {}

    public record QuestionResult(
            int id,
            boolean correct,
            int correctIndex
    ) {}

    public record QuizResult(
            int score,
            int total,
            List<QuestionResult> results
    ) {}

    public java.util.Set<Integer> getCurrentQuestionIds() {
        return currentQuiz.stream()
                .map(QuizQuestion::getId)
                .collect(Collectors.toSet());
    }
}
