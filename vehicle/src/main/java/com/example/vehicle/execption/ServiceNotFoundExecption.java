package com.example.vehicle.execption;

public class ServiceNotFoundExecption extends RuntimeException{
    public ServiceNotFoundExecption(String message){
        super(message);
    }
}
