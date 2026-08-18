package com.ecommerce.ims.auth.controller;

import com.ecommerce.ims.auth.dto.AuthRequestDto;
import com.ecommerce.ims.auth.entity.UserCredential;
import com.ecommerce.ims.auth.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService service;

    @PostMapping("/register")
    public ResponseEntity<String> addNewUser(@RequestBody UserCredential user) {
        return new ResponseEntity<>(service.saveUser(user), HttpStatus.CREATED);
    }

    // Now this endpoint only asks for username and password!
    @PostMapping("/token")
    public ResponseEntity<String> getToken(@RequestBody AuthRequestDto authRequest) {
        return new ResponseEntity<>(service.generateToken(authRequest.getUsername(), authRequest.getPassword()), HttpStatus.OK);
    }

    @GetMapping("/validate")
    public ResponseEntity<String> validateToken(@RequestParam("token") String token) {
        try {
            service.validateToken(token);
            return new ResponseEntity<>("Token is valid", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Token is invalid or expired", HttpStatus.UNAUTHORIZED);
        }
    }
}