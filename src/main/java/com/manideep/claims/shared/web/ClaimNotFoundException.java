package com.manideep.claims.shared.web;

import java.util.UUID;

public class ClaimNotFoundException extends RuntimeException{
    public ClaimNotFoundException(UUID claimID){

        super("Claim not found: " + claimID);
    }
}
