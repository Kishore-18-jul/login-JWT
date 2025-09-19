package service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import Entity.LoginEntity;
import loginrepository.LoginRepository;

import java.util.List;
import java.util.Optional;

@Service
public class LoginServiceImp implements LoginService {

    @Autowired
    private LoginRepository lr;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public LoginEntity save(LoginEntity login) {
        // Encode password before saving
        login.setPassword(passwordEncoder.encode(login.getPassword()));
        return lr.save(login);
    }

    @Override
    public List <LoginEntity> getAllLogins() {
    	
        return lr.findAll();
    }

    @Override
    public LoginEntity updateLogin(Long id, LoginEntity updatedLogin) {
        Optional<LoginEntity> existingLogin = lr.findById(id);
        if (existingLogin.isPresent()) {
            LoginEntity login = existingLogin.get();
            login.setName(updatedLogin.getName());
            login.setPassword(updatedLogin.getPassword());
            // Update other fields if any
            return lr.save(login);
        } else {
            throw new RuntimeException("Login not found with id " + id);
        }
    }

    @Override
    public void deleteLogin(Long id) {
        if (lr.existsById(id)) {
            lr.deleteById(id);
        } else {
            throw new RuntimeException("Login not found with id " + id);
        }
    }
    
    @Override
    public LoginEntity findByEmail(String email) {
        return lr.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));
    }
}
