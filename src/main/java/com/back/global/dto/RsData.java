package com.back.global.dto;

import com.back.standard.modelType.ResultType;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RsData<T> implements ResultType {
    private String resultCode;
    private String msg;
    private T data; //어떤 데이터가 올지 모르니 제너릭으로 남긴다.

    public RsData(String resultCode, String msg){
        //쓰기 작업 등 넣을 데이터가 없을 경우
        this.resultCode=resultCode;
        this.msg=msg;
    }
}
