package jude.carrot.apiserver.domain.user.exception;

import jude.carrot.apiserver.service.exception.CustomException;
import jude.carrot.apiserver.service.status.Status;
import lombok.Getter;

@Getter
public class NotAuthorizeException extends CustomException {
    public NotAuthorizeException(Status status){
        super(status);
    }
}
