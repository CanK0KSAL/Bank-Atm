package com.canbey.bankatm.exception;


    public class ValidationException extends RuntimeException{
        public ValidationException(String message){
            super(message);
        }
    }