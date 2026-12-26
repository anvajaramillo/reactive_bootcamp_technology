package com.reactive.bootcamp.technology.domain.exceptions;

import com.reactive.bootcamp.technology.domain.enums.TechnicalMessage;

public class TechnicalException extends ProcessorException {

    public TechnicalException(Throwable cause, TechnicalMessage technicalMessage) {
        super(cause, technicalMessage);
    }
}
