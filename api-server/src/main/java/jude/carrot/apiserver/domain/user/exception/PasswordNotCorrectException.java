package jude.carrot.apiserver.domain.user.exception;

import jude.carrot.apiserver.service.exception.CustomException;
import jude.carrot.apiserver.service.status.Status;
import lombok.Getter;

@Getter
public class PasswordNotCorrectException extends CustomException {
    public PasswordNotCorrectException(Status status){
        super(status);
    }
}
