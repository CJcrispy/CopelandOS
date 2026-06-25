package com.copelandos.auth.exception;

public class PasswordChangeRequiredException extends RuntimeException {

    public PasswordChangeRequiredException() {
        super("Password change required before accessing this resource");
    }
}
