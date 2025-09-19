package service;
import Entity.LoginEntity;
import java.util.List;

public interface LoginService {

    LoginEntity save(LoginEntity login);

    List<LoginEntity> getAllLogins();

    LoginEntity updateLogin(Long id, LoginEntity updatedLogin);

    void deleteLogin(Long id);
    
    LoginEntity findByEmail(String email);
}