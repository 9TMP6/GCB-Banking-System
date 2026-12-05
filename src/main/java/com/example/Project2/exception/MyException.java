package com.example.Project2.exception;

import com.example.Project2.enums.APIResponseCode;

public class MyException extends RuntimeException {
    private String code;
    private String message;

    public MyException(APIResponseCode apiResponseCode) {
        super(apiResponseCode.getMessage());
        this.code = apiResponseCode.getCode();
        this.message = apiResponseCode.getMessage();
    }

    public MyException(String code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    @Override
    public String getMessage() {
        return message;
    }
}
