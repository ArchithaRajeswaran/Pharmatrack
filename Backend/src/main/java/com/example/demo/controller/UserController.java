package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.model.ResponseModel;
import com.example.demo.repository.UserRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@CrossOrigin("*")
public class UserController {

    @Autowired
    private UserRepository userRepo;

    // SIGNUP
    @PostMapping("/signup")
    public ResponseEntity<ResponseModel> signup(@RequestBody User user) {

        User saved = userRepo.save(user);

        ResponseModel response = new ResponseModel(
                "success",
                "Signup successful",
                saved
        );

        return ResponseEntity.ok(response);
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<ResponseModel> login(@RequestBody User user) {

        User existing = userRepo.findByEmail(user.getEmail());

        if (existing == null) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ResponseModel(
                            "error",
                            "Email not found",
                            null
                    ));
        }

        if (!existing.getPassword().equals(user.getPassword())) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(new ResponseModel(
                            "error",
                            "Wrong password",
                            null
                    ));
        }

        return ResponseEntity.ok(
                new ResponseModel(
                        "success",
                        "Login successful",
                        existing
                )
        );
    }
}
