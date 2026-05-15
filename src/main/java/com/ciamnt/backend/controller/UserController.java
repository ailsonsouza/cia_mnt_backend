package com.ciamnt.backend.controller;

import com.ciamnt.backend.dto.UserDTO;
import com.ciamnt.backend.model.User;
import com.ciamnt.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public List<UserDTO> getAll() {
        return userService.findAll().stream()
                .map(UserDTO::new)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(new UserDTO(userService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<UserDTO> create(@RequestBody Map<String, Object> payload) {
        User user = new User();
        user.setName((String) payload.get("name"));
        user.setPassword((String) payload.get("password"));

        Long sectionId = Long.valueOf(payload.get("section_id").toString());
        Long levelId = Long.valueOf(payload.get("level_id").toString());

        User savedUser = userService.create(user, sectionId, levelId);
        return new ResponseEntity<>(new UserDTO(savedUser), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UserDTO> update(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        User user = new User();
        user.setName((String) payload.get("name"));
        
        if (payload.containsKey("password")) {
            user.setPassword((String) payload.get("password"));
        }

        Long sectionId = Long.valueOf(payload.get("section_id").toString());
        Long levelId = Long.valueOf(payload.get("level_id").toString());

        User updatedUser = userService.update(id, user, sectionId, levelId);
        return ResponseEntity.ok(new UserDTO(updatedUser));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
