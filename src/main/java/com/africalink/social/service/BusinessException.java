package com.africalink.social.service;

/**
 * Exception métier levée par les services lors d'une violation de règle fonctionnelle.
 */
public class BusinessException extends Exception {

    public BusinessException(String message) {
        super(message);
    }
}
