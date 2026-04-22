package com.ruoyi.file.common;

import lombok.Data;

@Data
public class ResultWrapper<T> {
    private boolean success;
    private String msg;
    private T data;
}