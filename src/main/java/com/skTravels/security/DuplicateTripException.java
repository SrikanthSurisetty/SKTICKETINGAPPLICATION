package com.skTravels.security;

@SuppressWarnings("serial")
public class DuplicateTripException extends RuntimeException {
    public DuplicateTripException(String message) {
        super(message);
    }
}