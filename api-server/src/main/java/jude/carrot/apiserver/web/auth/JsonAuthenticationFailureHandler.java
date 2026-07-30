package jude.carrot.apiserver.web.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jude.carrot.apiserver.service.status.Status;
import jude.carrot.apiserver.web.response.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

import static jude.carrot.apiserver.service.status.Status.AUTH_FAIL;
import static jude.carrot.apiserver.service.status.Status.SECURITY_ERROR;
import static jude.carrot.apiserver.service.status.Status.VALID_FAIL;

@Component
@RequiredArgsConstructor
@Slf4j
public class JsonAuthenticationFailureHandler implements AuthenticationFailureHandler {
    private final ObjectMapper mapper;

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                         AuthenticationException exception) throws IOException {
        if (exception instanceof LoginValidationException validationException) {
            writeResponse(response, VALID_FAIL.getHttpStatus().value(),
                    ApiResponse.failFrom(validationException.getViolations(), VALID_FAIL.getCode(), VALID_FAIL.getDetailMessage()));
            return;
        }
        Status status = exception instanceof BadCredentialsException ? AUTH_FAIL : SECURITY_ERROR;
        if (status == SECURITY_ERROR) {
            log.error("unexpected authentication exception", exception);
        }
        writeResponse(response, status.getHttpStatus().value(),
                ApiResponse.failFrom(status.getCode(), status.getDetailMessage()));
    }

    private void writeResponse(HttpServletResponse response, int httpStatus, ApiResponse<?> apiResponse) throws IOException {
        response.setStatus(httpStatus);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(mapper.writeValueAsString(apiResponse));
    }
}
