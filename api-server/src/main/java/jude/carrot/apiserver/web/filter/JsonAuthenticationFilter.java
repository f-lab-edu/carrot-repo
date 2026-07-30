package jude.carrot.apiserver.web.filter;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jude.carrot.apiserver.domain.user.web.request.UserRequest;
import jude.carrot.apiserver.web.auth.LoginValidationException;
import jude.carrot.apiserver.web.dto.ValidFailDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Set;

import static jude.carrot.apiserver.domain.user.web.request.UserRequest.*;

@Slf4j
@Component
public class JsonAuthenticationFilter extends UsernamePasswordAuthenticationFilter {
    private final ObjectMapper mapper;
    private final Validator validator;
    private final String loginUrl;

    public JsonAuthenticationFilter(ObjectMapper mapper,
                                    Validator validator,
                                    @Value("${jude.auth.default-url}") String defaultUrl,
                                    @Value("${jude.auth.login-url}") String loginUrl
    ){
        super();
        this.mapper = mapper;
        this.validator = validator;
        this.loginUrl = defaultUrl + loginUrl;
        setFilterProcessesUrl(this.loginUrl);
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {
        if (!request.getMethod().equals("POST")) {
            throw new AuthenticationServiceException("Authentication method not supported: " + request.getMethod());
        }
        LoginRequest loginRequest = parse(request, LoginRequest.class);
        if (loginRequest == null) {
            loginRequest = new LoginRequest();
        }
        validate(loginRequest);
        String username = fetchUsername(loginRequest);
        String password = fetchPassword(loginRequest);
        UsernamePasswordAuthenticationToken authRequest = UsernamePasswordAuthenticationToken.unauthenticated(username,
                password);
        setDetails(request, authRequest);
        return this.getAuthenticationManager().authenticate(authRequest);
    }

    private void validate(LoginRequest loginRequest) {
        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(loginRequest);
        if (!violations.isEmpty()) {
            List<ValidFailDto> data = violations.stream()
                    .map(violation -> ValidFailDto.from(violation.getPropertyPath().toString(), violation.getMessage()))
                    .toList();
            throw new LoginValidationException(data);
        }
    }

    private <T> T parse(HttpServletRequest request, Class<T> clazz){
        try (InputStream inputStream = request.getInputStream()){
            return mapper.convertValue(inputStream,clazz);
        }catch (IOException e){
            log.error("exception", e);
            return null;
        }
    }
    private String fetchUsername(LoginRequest loginRequest){

        String email = loginRequest.getEmail();
        return StringUtils.hasText(email) ? email : "";
    }

    private String fetchPassword(LoginRequest loginRequest){
        String password = loginRequest.getPassword();
        return StringUtils.hasText(password) ? password : "";
    }
}
