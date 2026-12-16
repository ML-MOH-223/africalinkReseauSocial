package com.africalink.social.service;

/**
 * Exception métier d'authentification contenant un message prêt à être affiché en français.
 */
public class AuthException extends Exception {

    private static final long serialVersionUID = 1L;

    public AuthException(String message) {
        super(message);
    }
}
