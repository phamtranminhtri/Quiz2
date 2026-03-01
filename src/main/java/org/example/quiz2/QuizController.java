package org.example.quiz2;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RestController
public class QuizController {

    public record QuizResult(boolean success, String feedback) {}
    public record UserAnswer(Set<Integer> answer) {}
    public record RegistrationRequest(
            @Email(message = "Invalid email") String email,
            @Size(min = 5, message = "Password too short") String password
    ) {}


    private final QuizRepository quizRepository;
    private final QuizUserRepository quizUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final SolvedQuizRepository solvedQuizRepository;

    public QuizController(
            QuizRepository quizRepository,
            QuizUserRepository quizUserRepository,
            PasswordEncoder passwordEncoder,
            SolvedQuizRepository solvedQuizRepository
    ) {
        this.quizRepository = quizRepository;
        this.quizUserRepository = quizUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.solvedQuizRepository = solvedQuizRepository;
    }

    @PostMapping("/api/quizzes")
    public ResponseEntity<Quiz> postQuizzes(
            @Valid @RequestBody Quiz quiz,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        QuizUser quizUser = quizUserRepository.findQuizUserByEmail(userDetails.getUsername()).get();
        quiz.setOwner(quizUser);
        quizRepository.save(quiz);
        return new ResponseEntity<>(quiz, HttpStatus.OK);
    }

    @GetMapping("/api/quizzes/{id}")
    public ResponseEntity<Quiz> getQuizzesId(@PathVariable int id) {
        Optional<Quiz> quiz = quizRepository.findById(id);
        if (quiz.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        return new ResponseEntity<>(quiz.get(), HttpStatus.OK);
    }

    @GetMapping("/api/quizzes")
    public ResponseEntity<Page<Quiz>> getQuizMap(@RequestParam int page) {
        PageRequest pageRequest = PageRequest.of(page, 10);
        Page<Quiz> quizPage = quizRepository.findAll(pageRequest);
        return new ResponseEntity<>(quizPage, HttpStatus.OK);
    }

    @PostMapping("/api/quizzes/{id}/solve")
    public ResponseEntity<QuizResult> postQuizzesIdSolve(
            @PathVariable int id,
            @RequestBody UserAnswer userAnswer,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        Optional<Quiz> quiz = quizRepository.findById(id);
        if (quiz.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        Set<Integer> quizAnswer = quiz.get().getAnswer();
        QuizResult result;
        if (userAnswer.answer().equals(quizAnswer)) {
            result = new QuizResult(true, "Congratulations, you're right!");
            QuizUser quizUser = quizUserRepository.findQuizUserByEmail(userDetails.getUsername()).get();
            solvedQuizRepository.save(new SolvedQuiz(LocalDateTime.now(), quizUser, quiz.get()));
        } else {
            result = new QuizResult(false, "Wrong answer! Please, try again.");
        }
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @PostMapping("/actuator/shutdown")
    public String postShutdown() {
        return "Nah, I'm done.";
    }

    @PostMapping("/api/register")
    public ResponseEntity<String> postRegister(@Valid @RequestBody RegistrationRequest registrationRequest) {
        if (quizUserRepository.findQuizUserByEmail(registrationRequest.email()).isPresent()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Email taken!");
        }

        QuizUser user = new QuizUser();
        user.setEmail(registrationRequest.email());
        user.setPassword(passwordEncoder.encode(registrationRequest.password()));
        quizUserRepository.save(user);

        return ResponseEntity.status(HttpStatus.OK).body("Register Ok :D");
    }

    @DeleteMapping("/api/quizzes/{id}")
    public ResponseEntity<String> deleteQuizzesId(
            @PathVariable int id,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        String email = userDetails.getUsername();
        Optional<Quiz> quiz = quizRepository.findById(id);
        if (quiz.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No quiz found");
        }
        if (!quiz.get().getOwner().getEmail().equals(email)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not your quiz!");
        }

        quizRepository.delete(quiz.get());

        return ResponseEntity.status(HttpStatus.NO_CONTENT).body("Deleted!");
    }

    @GetMapping("/api/quizzes/completed")
    public ResponseEntity<Page<SolvedQuiz>> completed(
            @RequestParam int page,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        QuizUser quizUser = quizUserRepository.findQuizUserByEmail(userDetails.getUsername()).get();
        PageRequest pageRequest = PageRequest.of(page, 10, Sort.by("completedAt"));
        Page<SolvedQuiz> solvedQuizPage = solvedQuizRepository.findAllByQuizUser(quizUser, pageRequest);
        return ResponseEntity.ok(solvedQuizPage);
    }

}
