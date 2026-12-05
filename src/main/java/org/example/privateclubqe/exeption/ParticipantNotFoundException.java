package org.example.privateclubqe.exeption;

import org.springframework.http.HttpStatus;

public class ParticipantNotFoundException extends RuntimeException {
    public ParticipantNotFoundException(HttpStatus notFound, String message) {
        super(message);
    }
}
