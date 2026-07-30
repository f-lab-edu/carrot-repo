package jude.carrot.apiserver.domain.user.exception;

import jude.carrot.apiserver.service.exception.CustomException;
import jude.carrot.apiserver.service.status.Status;
import lombok.Getter;

@Getter
public class UserNotFoundException extends CustomException {
    public UserNotFoundException(Status status){
        super(status);
    }
}
