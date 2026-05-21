package com.wsh.hpu.common.Api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Result<T> implements Serializable {
    private String code; // 1成功 0和其他数字代表失败
    private String message;
    private T data;

    // 成功
    public static<T> Result<T> success() {
        Result<T> result = new Result<T>();
        result.setCode("1");
        return result;
    }
    public static<T> Result<T> success(T data) {
        Result<T> result = new Result<T>();
        result.setCode("1");
        result.setData(data);
        return result;
    }
    //失败
    public static<T> Result<T> error(String message) {
        Result<T> result = new Result<T>();
        result.setCode("0");
        result.setMessage(message);
        return result;
    }

}
