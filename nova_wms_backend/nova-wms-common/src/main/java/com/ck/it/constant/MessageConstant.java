package com.ck.it.constant;

/**
 * Package: constant
 * Description:
 * <p>
 *     信息提示常量类
 * {@code @Author} Liang-ht
 * {@code @Create} 2026-2026/8/2 21:59
 */

public final class MessageConstant {
	public static final String PASSWORD_ERROR = "密码错误";
	public static final String ACCOUNT_NOT_FOUND = "账号不存在";
	public static final String ACCOUNT_LOCKED = "账号被锁定";
	public static final String ACCOUNT_LOGIN_EXPIRED = "登录凭证无效或已过期";

	public static final String ALREADY_EXISTS = "已存在";
	public static final String UNKNOWN_ERROR = "未知错误";
	public static final String USER_NOT_LOGIN = "用户未登录";
	public static final String SHOPPING_CART_IS_NULL = "购物车数据为空，不能下单";
	public static final String LOGIN_FAILED = "登录失败";


	public static final String UPLOAD_FAILED = "文件上传失败";
	public static final String UPLOAD_FILE_NULL = "文件上传失败：文件为空文件";
	public static final String UPLOAD_FILE_TYPE_ERROR = "文件上传失败：文件类型不匹配";
	public static final String UPLOAD_FILE_SIZE_ERROR = "文件上传失败：文件过大";

	public static final String PASSWORD_EDIT_FAILED = "密码修改失败";
	public static final String ORDER_STATUS_ERROR = "订单状态错误";
	public static final String ORDER_NOT_FOUND = "订单不存在";
	public static final String REQUEST_DATA_EMPTY = "传入数据为空";

	public static final String CABINET_STATUS_ERROR = "柜机状态有问题或未查询到柜机";
	public static final String CABINET_COMPARTMENT_FULL = "未查询到有可用柜口";

	public static final String LOG_ERROR_CANT_GET_IMEI = "无法从心跳topic中提取IMEI,topic = {}";
	/** 订单状态相关 */
	public static final String USER_DEPOSIT_CLOTHES = "用户下单存衣";
	public static final String AREA_ADMIN_PICKUP = "区域管理员取货";
	public static final String DELIVERED_TO_LAUNDRY  = "洗衣店确认收货";
	public static final String ADMIN_CONFIRM_FINAL_PRICE = "管理员确认最终价格";
	public static final String WASH_FINISHED = "洗衣店确认衣物洗护完成";
	public static final String AREA_ADMIN_RETURN_CONFIRMED = "区域管理员返货";
	public static final String USER_PICKUP_CLOTHES = "用户取洗护完成的衣物";
	public static final String ORDER_NOT_PAID = "该订单未付款，无法开柜";

	public static final String REWASH_NO_NEED_CONFIRM_PRICE = "订单反洗中，无需确认最终价格";
	public static final String REWASH_NO_NEED_PAY = "订单反洗中，无需付款";
}
