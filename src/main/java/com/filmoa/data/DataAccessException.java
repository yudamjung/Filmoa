package com.filmoa.data;

/** 저장소(DB) 작업이 실패했을 때. 화면은 이 예외를 받아 저장 실패(P7)·삭제 실패(P8)·DB 연결 실패(P9) 팝업을 띄운다. */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
