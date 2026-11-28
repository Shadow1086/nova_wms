package com.ck.it.constant;

/**
 * 统一响应业务状态码。
 *
 * <p>这些是响应体中的业务码，不等同于 HTTP 状态码。</p>
 */
public enum ResultCode {
	SUCCESS(0, "操作成功"),
	PARAM_ERROR(1001, "请求参数错误"),
	UNAUTHORIZED(1002, "请先登录"),
	FORBIDDEN(1003, "无权限访问"),
	NOT_FOUND(1004, "资源不存在"),
	CONFLICT(1005, "数据或状态冲突"),
	BUSINESS_ERROR(2001, "业务处理失败"),
	SYSTEM_ERROR(9000, "系统繁忙，请稍后重试"),
	PAYMENT_ERROR(1006, "支付失败");

	private final int code;
	private final String message;

	ResultCode(int code, String message) {
		this.code = code;
		this.message = message;
	}

	public int getCode() {
		return code;
	}

	public String getMessage() {
		return message;
	}
}
