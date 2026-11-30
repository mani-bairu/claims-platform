package com.manideep.claims.shared.web;

public class InvalidPolicyException extends RuntimeException{
    public InvalidPolicyException(String message){
        super(message);

    }
}
