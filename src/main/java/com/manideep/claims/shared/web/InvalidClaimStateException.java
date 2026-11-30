package com.manideep.claims.shared.web;

public class InvalidClaimStateException extends RuntimeException{

    public InvalidClaimStateException(String message){
        super(message);

    }
}
