package controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import Entity.LoginEntity;
import service.LoginService;

@RestController
@RequestMapping("/api/logins")
public class LoginController {

    private final LoginService loginService;

    @Autowired
    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping
    public ResponseEntity<LoginEntity> createLogin(@RequestBody LoginEntity login) {
        LoginEntity createdLogin = loginService.save(login);
        return ResponseEntity.ok(createdLogin);
    }

    @GetMapping
    public ResponseEntity<List<LoginEntity>> getAllLogins() {
        List<LoginEntity> logins = loginService.getAllLogins();
        return ResponseEntity.ok(logins);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LoginEntity> updateLogin(@PathVariable Long id, @RequestBody LoginEntity updatedLogin) {
        try {
            LoginEntity updated = loginService.updateLogin(id, updatedLogin);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLogin(@PathVariable Long id) {
        try {
            loginService.deleteLogin(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
