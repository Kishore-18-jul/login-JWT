package controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import Entity.LoginEntity;
import dto.JwtResponse;
import dto.LoginRequest;
import dto.MessageResponse;
import dto.SignupRequest;
import loginrepository.LoginRepository;
import security.UserPrincipal;
import util.JwtUtils;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    AuthenticationManager authenticationManager;
    
    @Autowired
    LoginRepository loginRepository;
    
    @Autowired
    PasswordEncoder encoder;
    
    @Autowired
    JwtUtils jwtUtils;
    
    @PostMapping("/signin")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        
        System.out.println("🔐 Login attempt for email: " + loginRequest.getEmail());
        
        try {
            Authentication authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(), 
                            loginRequest.getPassword()));
            
            System.out.println("✅ Authentication successful for: " + loginRequest.getEmail());
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateJwtToken(authentication);
            
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            String role = userPrincipal.getAuthorities().iterator().next().getAuthority();
            
            return ResponseEntity.ok(new JwtResponse(jwt, 
                                                    userPrincipal.getEmail(), 
                                                    userPrincipal.getName(),
                                                    role));
        } catch (Exception e) {
            System.out.println("❌ Authentication failed for: " + loginRequest.getEmail());
            System.out.println("❌ Error: " + e.getMessage());
            return ResponseEntity.status(401).body(new MessageResponse("Invalid email or password", false));
        }
    }
    
    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@RequestBody SignupRequest signUpRequest) {
        
        System.out.println("📝 Signup attempt for email: " + signUpRequest.getEmail());
        
        if (loginRepository.existsByEmail(signUpRequest.getEmail())) {
            System.out.println("⚠️ Email already exists: " + signUpRequest.getEmail());
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Error: Email is already in use!", false));
        }
        
        // Create new user's account
        LoginEntity user = new LoginEntity();
        user.setName(signUpRequest.getName());
        user.setEmail(signUpRequest.getEmail());
        user.setPassword(encoder.encode(signUpRequest.getPassword()));
        user.setRole(signUpRequest.getRole() != null ? signUpRequest.getRole() : "USER");
        
        loginRepository.save(user);
        
        System.out.println("✅ User created successfully: " + signUpRequest.getEmail());
        System.out.println("🔑 Password encoded and saved");
        
        return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
    }
}