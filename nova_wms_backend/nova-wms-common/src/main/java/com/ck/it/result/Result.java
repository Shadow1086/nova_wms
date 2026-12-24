package com.ck.it.result;

import com.ck.it.constant.ResultCode;

import java.util.List;

public final class Result<T> {
    private final int code;
    private final String message;
    private final T data;

    private Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    public static Result<Void> ok() {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), null);
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }

    public static <T> Result<PageData<T>> okPage(List<T> records, long total) {
        return ok(new PageData<>(records, total));
    }

    public static <T> Result<T> fail(String message) {
        return fail(ResultCode.BUSINESS_ERROR, message);
    }

    public static <T> Result<T> fail(ResultCode resultCode, String message, T data) {
        return new Result<>(resultCode.getCode(), message, data);
    }

    public static <T> Result<T> fail(ResultCode resultCode) {
        return fail(resultCode, resultCode.getMessage());
    }

    public static <T> Result<T> fail(ResultCode resultCode, String message) {
        return new Result<>(resultCode.getCode(), message, null);
    }

    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }

    public static final class PageData<T> {
        private final List<T> records;
        private final long total;

        private PageData(List<T> records, long total) {
            this.records = records;
            this.total = total;
        }

        public List<T> getRecords() {
            return records;
        }

        public long getTotal() {
            return total;
        }
    }
}
