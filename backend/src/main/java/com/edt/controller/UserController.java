package com.edt.controller;

import com.edt.dto.UserDto;
import com.edt.model.entity.identity.Person;
import com.edt.model.entity.identity.User;
import com.edt.model.entity.identity.Role;
import com.edt.repository.PersonRepository;
import com.edt.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final PersonRepository personRepository;

    public UserController(UserRepository userRepository, PersonRepository personRepository) {
        this.userRepository = userRepository;
        this.personRepository = personRepository;
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers() {
        // Fetch all users
        List<User> users = userRepository.findAll();
        
        // Fetch all persons to map names
        List<Person> persons = personRepository.findAll();
        Map<Long, Person> userPersonMap = persons.stream()
            .filter(p -> p.getUser() != null)
            .collect(Collectors.toMap(p -> p.getUser().getId(), p -> p));

        List<UserDto> userDtos = users.stream().map(user -> {
            Person person = userPersonMap.get(user.getId());
            
            String roleName = user.getRoles().stream()
                .findFirst()
                .map(Role::getName)
                .map(Enum::name)
                .orElse("UNKNOWN");

            return new UserDto(
                user.getId(),
                user.getEmail(),
                person != null ? person.getFirstName() : "Non",
                person != null ? person.getLastName() : "Défini",
                roleName,
                user.getCreatedAt()
            );
        }).collect(Collectors.toList());

        return ResponseEntity.ok(userDtos);
    }
}
