package com.chj.rpc.message;

import lombok.Data;

import java.util.Objects;
@Data
public class Response {
    private int requestId;
    private Object result;
    private int code;
    private String errorMessage;
    public static Response fail(String errorMessage,int requestId){
        Response response=new Response();
        response.setErrorMessage(errorMessage);
        response.setCode(400);
        response.setRequestId(requestId);
        return response;
    }
    public static Response success(Object result,int requestId){
        Response response=new Response();
        response.setResult(result);
        response.setCode(200);
        response.setRequestId(requestId);
        return response;
    }
}
