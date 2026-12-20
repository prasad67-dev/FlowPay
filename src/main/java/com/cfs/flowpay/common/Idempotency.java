package com.cfs.flowpay.common;

public class Idempotency {

    private Idempotency(){

    }

    public static void validate(String key){

        if(key==null || !key.matches("[A-Za-z0-9_-]{8,100}")){
            throw ApiException.bad("Idempotency key muist contain 8-100 letters,digits,underscores os hyphens");
        }
    }
}
