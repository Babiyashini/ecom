package Worklink.controllers;


import Worklink.dto.UserResponse;
import Worklink.entities.User;
import Worklink.repositories.UserRepository;
import Worklink.services.UserService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.security.Provider;
import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/users")

public class UserController {

    private final UserRepository userRepository;
    private final UserService userService;

    @GetMapping
    public List<UserResponse> getAllUsers(){
        return userRepository.findAll()
                .stream()
                .map(user -> new UserResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getCreatedAt()
                ))
                .toList();

    }


    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable Long id){
        User user = userRepository.findById(id).orElse(null);

        if (user == null){
            return null;
        }

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }

    @PostMapping
    public UserResponse createUser(@RequestBody User user){
        User saveduser = userService.createUser(user);

        return new UserResponse(
                saveduser.getId(),
                saveduser.getName(),
                saveduser.getEmail(),
                saveduser.getCreatedAt()
        );
    }
}
