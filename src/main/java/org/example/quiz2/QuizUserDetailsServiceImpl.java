package org.example.quiz2;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class QuizUserDetailsServiceImpl implements UserDetailsService {
    private final QuizUserRepository quizUserRepository;

    public QuizUserDetailsServiceImpl(QuizUserRepository quizUserRepository) {
        this.quizUserRepository = quizUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        QuizUser user = quizUserRepository.findQuizUserByEmail(username).orElseThrow(
                () -> new UsernameNotFoundException("Email not found")
        );
        return new QuizUserAdapter(user);
    }
}
