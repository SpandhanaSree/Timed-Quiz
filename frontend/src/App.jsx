import "./App.css";

import { useEffect, useState, useRef } from "react";

function App() {
  const [questions, setQuestions] = useState([]);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [answers, setAnswers] = useState({});
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [timeLeft, setTimeLeft] = useState(120);
  const [result, setResult] = useState(null);
const [submitted, setSubmitted] = useState(false);
const submissionStarted = useRef(false);

  useEffect(() => {
    fetch("https://timed-quiz-backend.onrender.com/api/quiz")
      .then((response) => {
        if (!response.ok) {
          throw new Error("Failed to fetch quiz questions");
        }
        return response.json();
      })
      .then((data) => {
        setQuestions(data);
        setLoading(false);
      })
      .catch((error) => {
        setError(error.message);
        setLoading(false);
      });
  }, []);


const submitQuiz = async () => {
  if (submissionStarted.current) return;

  submissionStarted.current = true;
  setSubmitted(true);

  try {
    const response = await fetch(
      "https://timed-quiz-backend.onrender.com/api/quiz/submit",
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          answers: answers,
        }),
      }
    );

    if (!response.ok) {
      const errorMessage = await response.text();
      throw new Error(`Submission failed: ${response.status} ${errorMessage}`);
    }

    const data = await response.json();
    setResult(data);
  } catch (error) {
    console.error(error);
    submissionStarted.current = false;
    setSubmitted(false);
  }
};

const startNewQuiz = async () => {
  submissionStarted.current = false;

  setLoading(true);
  setError("");
  setQuestions([]);
  setResult(null);
  setAnswers({});
  setCurrentIndex(0);
  setTimeLeft(120);
  setSubmitted(false);

  try {
const response = await fetch(
  "https://timed-quiz-backend.onrender.com/api/quiz"
);
    if (!response.ok) {
      throw new Error("Failed to fetch new quiz questions");
    }

    const data = await response.json();
    setQuestions(data);
  } catch (error) {
    setError(error.message);
  } finally {
    setLoading(false);
  }
};

useEffect(() => {
  if (timeLeft === 0 && questions.length > 0 && !submitted) {
    submitQuiz();
  }
}, [timeLeft, questions.length, submitted]);


useEffect(() => {
  if (questions.length === 0 || submitted) return;

  const timer = setInterval(() => {
    setTimeLeft((previousTime) => {
      if (previousTime <= 1) {
        clearInterval(timer);
        return 0;
      }

      return previousTime - 1;
    });
  }, 1000);

  return () => clearInterval(timer);
}, [questions.length, submitted]); 

  const handleAnswer = (optionIndex) => {
    const questionId = questions[currentIndex].id;

    setAnswers((previousAnswers) => ({
      ...previousAnswers,
      [questionId]: optionIndex,
    }));
  };

  if (loading) {
    return <h2>Loading quiz...</h2>;
  }

  if (error) {
    return <h2>{error}</h2>;
  }

  if (questions.length === 0) {
    return <h2>No questions available</h2>;
  }


if (result) {
  return (
    <div className="quiz-container result-container">
  <h1>Quiz Completed!</h1>

      <h2>
        Your Score: {result.score} / {result.total}
      </h2>

      <h3>Answer Review</h3>

      {result.results.map((item, index) => (
        <div key={item.id}>
          <p>
            Question {index + 1}:{" "}
            {item.correct ? "Correct" : "Incorrect"}
          </p>
        </div>
      ))}

      <button onClick={startNewQuiz}>
  Try Again
</button>
    </div>
  );
}


  const currentQuestion = questions[currentIndex];

  const minutes = Math.floor(timeLeft / 60);
const seconds = timeLeft % 60;

 return (
  <div className="quiz-container">
      <h3 className="timer"> {String(minutes).padStart(2, "0")}:
  {String(seconds).padStart(2, "0")}
</h3>
      <h1>Timed Quiz App</h1>

      <h3>
        Question {currentIndex + 1} of {questions.length}
      </h3>

      <h2>{currentQuestion.question}</h2>

      {currentQuestion.options.map((option, index) => (
        <div key={index}>
          <label>
            <input
              type="radio"
              name={`question-${currentQuestion.id}`}
              checked={answers[currentQuestion.id] === index}
              onChange={() => handleAnswer(index)}
              disabled={submitted}
            />
            {option}
          </label>
        </div>
      ))}

      <br />

      <button
        onClick={() => setCurrentIndex(currentIndex - 1)}
        disabled={currentIndex === 0}
      >
        Previous
      </button>

      <button
        onClick={() => setCurrentIndex(currentIndex + 1)}
        disabled={currentIndex === questions.length - 1}
      >
        Next
      </button>

      <button
  onClick={submitQuiz}
  disabled={submitted}
>
  Submit Quiz
</button>
    </div>
  );
}

export default App;
