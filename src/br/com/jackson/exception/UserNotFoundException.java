package br.com.jackson.exception;

import br.com.jackson.model.UserModel;

public class UserNotFoundException extends RuntimeException{
    public UserNotFoundException(String message) {
        super(message);
    }
}
