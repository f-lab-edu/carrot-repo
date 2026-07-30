package jude.carrot.apiserver.web.auth;

import jude.carrot.apiserver.web.dto.ValidFailDto;
import lombok.Getter;
import org.springframework.security.core.AuthenticationException;

import java.util.List;

@Getter
public class LoginValidationException extends AuthenticationException {

    private final List<ValidFailDto> violations;

    public LoginValidationException(List<ValidFailDto> violations) {
        super("login request validation failed");
        this.violations = violations;
    }
}
