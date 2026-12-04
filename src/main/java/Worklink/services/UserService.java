package Worklink.services;


import Worklink.entities.User;
import Worklink.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User createUser(User user) {

        String encodePassword =
                passwordEncoder.encode(user.getPassword());

        user.setPassword(encodePassword);

        return userRepository.save(user);
    }
}
