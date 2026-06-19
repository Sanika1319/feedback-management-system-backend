package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.request.LoginRequest;
import com.example.demo.service.CustomUserDetailsService;
import com.example.demo.service.JwtService;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class AuthController {
    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtService jwtService;

    @Autowired
    private CustomUserDetailsService customUserDetailsService;

    @PostMapping("/register")
    public ResponseEntity<?> saveUser(@RequestBody User user){
        System.out.println(user+" before");
        User savedUser = userService.saveUser(user);
        System.out.println(user+" after");
        return  ResponseEntity.status(HttpStatus.CREATED).body(savedUser);

    }
    @PostMapping("/login")  
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest loginRequest) throws Exception {
        Authentication authenticate = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(
                        loginRequest.getEmail(), loginRequest.getPassword())
                );

        if(authenticate.isAuthenticated()){
            String jwt = jwtService.generateToken(customUserDetailsService.loadUserByUsername(loginRequest.getEmail()));
            return new ResponseEntity<>(jwt,HttpStatus.OK);
        }else{
            return new ResponseEntity<>("Unauthorized user",HttpStatus.UNAUTHORIZED);
        }
    }
}
