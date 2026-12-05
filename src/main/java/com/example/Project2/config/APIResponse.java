package com.example.Project2.config;

import com.example.Project2.enums.APIResponseCode;
import com.example.Project2.exception.MyException;
import lombok.Data;
import lombok.Getter;

@Getter
public class APIResponse<T> {
    String code;
    String message;
    T data;

    public APIResponse(T data, String code, String message) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public APIResponse(T data, APIResponseCode apiResponseCode) {
        this.code = apiResponseCode.getCode();
        this.message = apiResponseCode.getMessage();
        this.data = data;
    }

    public static <T> APIResponse<T> success(T data, String message) {
        return new APIResponse<>(data, APIResponseCode.SUCCESS.getCode(), message);
    }

    public static <T> APIResponse<T> error(MyException ex) {
        return new APIResponse<>(null, ex.getCode(), ex.getMessage());
    }

}
