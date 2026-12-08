package com.techmanage.controller;

import com.techmanage.dto.UserRequest;
import com.techmanage.dto.UserResponse;
import com.techmanage.dto.UserPageResponse;
import com.techmanage.exception.InvalidPaginationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import com.techmanage.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserRequest user) {
        var created = userService.createUser(user.toEntity());
        URI location = URI.create("/api/users/" + created.getId());
        return ResponseEntity.created(location).body(UserResponse.from(created));
    }
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers().stream().map(UserResponse::from).toList());
    }
    @GetMapping("/page")
    public ResponseEntity<UserPageResponse> getUserPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (page < 0 || page > 10000 || size < 1 || size > 100) {
            throw new InvalidPaginationException();
        }
        var result = userService.getUserPage(PageRequest.of(page, size, Sort.by("id").ascending()));
        return ResponseEntity.ok(UserPageResponse.from(result));
    }
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(UserResponse.from(userService.getUserById(id)));
    }
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(@PathVariable Long id, @Valid @RequestBody UserRequest user) {
        return ResponseEntity.ok(UserResponse.from(userService.updateUser(id, user.toEntity())));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok("Usuário deletado com sucesso");
    }

}