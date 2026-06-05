package com.wsh.hpu.common.constant;

/**
 * 信息提示常量类 — mall 商城
 */
public class MessageConstant {

    // ========== 通用 ==========
    public static final String ALREADY_EXISTS = "已存在";
    public static final String UNKNOWN_ERROR = "未知错误";
    public static final String USER_NOT_LOGIN = "用户未登录";

    // ========== 用户/会员 ==========
    public static final String USER_NOT_FOUND = "用户不存在";
    public static final String ACCOUNT_NOT_FOUND = "账号不存在";
    public static final String ACCOUNT_LOCKED = "账号已被禁用";
    public static final String PASSWORD_ERROR = "密码错误";
    public static final String PASSWORD_EDIT_FAILED = "密码修改失败";
    public static final String LOGIN_FAILED = "登录失败";
    public static final String USERNAME_ALREADY_EXISTS = "用户名已存在";
    public static final String PHONE_ALREADY_EXISTS = "手机号已被注册";
    public static final String PASSWORD_SAME_AS_OLD = "新密码不能与旧密码相同";

    // ========== 验证码 ==========
    public static final String AUTH_CODE_EMPTY = "请输入验证码";
    public static final String AUTH_CODE_EXPIRED = "验证码已过期";
    public static final String AUTH_CODE_ERROR = "验证码错误";
    public static final String SMS_RATE_LIMIT_IP = "操作过于频繁，请稍后再试";
    public static final String SMS_RATE_LIMIT_PHONE = "验证码已发送，请60秒后再试";
    public static final String SMS_DAILY_LIMIT = "今日验证码发送次数已达上限";

    // ========== 商品/品牌/分类 ==========
    public static final String PRODUCT_NOT_FOUND = "商品不存在";
    public static final String BRAND_NOT_FOUND = "品牌不存在";
    public static final String CATEGORY_HAS_CHILDREN = "有子类不能删除";
    public static final String SKU_NOT_FOUND = "没有找到对应的SKU库存";
    public static final String PRODUCT_PULL_OFFLINE = "商品已下架";

    // ========== 购物车 ==========
    public static final String CART_ITEM_NOT_FOUND = "商品不存在";
    public static final String CART_IS_EMPTY = "购物车为空";
    public static final String SHOPPING_CART_IS_NULL = "购物车数据为空，不能下单";
    public static final String CART_IS_EMPTY_FRIENDLY = "购物车空空如也，去选些你喜欢的东西吧";

    // ========== 订单 ==========
    public static final String ORDER_NOT_FOUND = "订单不存在";
    public static final String ORDER_STATUS_ERROR = "订单状态错误";
    public static final String ORDER_STATUS_NOT_PAY = "订单状态错误，不是待支付状态";
    public static final String ORDER_STATUS_NOT_DELIVER = "订单状态错误，不是待发货状态";
    public static final String ORDER_STATUS_NOT_COMPLETE = "订单状态错误，不是已完成状态";
    public static final String ORDER_STATUS_NOT_CLOSED = "订单状态错误，不是已关闭状态";
    public static final String ORDER_STATUS_NOT_CANCEL = "订单状态不允许取消";
    public static final String ORDER_STATUS_NOT_RECEIVED = "订单状态错误，不是已送达状态";
    public static final String ORDER_STATUS_NOT_SHIP_OR_PAY = "订单状态错误，不是待发货或未付款状态";
    public static final String ORDER_DELETED = "订单已删除";
    public static final String ORDER_SHIPPED_NO_NOTE = "订单已发货，不能修改备注";
    public static final String ORDER_ITEM_NOT_FOUND = "订单明细不存在";
    public static final String ORDER_SETTING_NOT_FOUND = "订单设置不存在";
    public static final String ORDER_NO_PERMISSION = "无权操作此订单";
    public static final String SKU_STOCK_NOT_FOUND = "商品SKU不存在";
    public static final String SKU_STOCK_INSUFFICIENT = "商品库存不足";
    public static final String ORDER_DUPLICATE = "订单已提交，请勿重复下单";
    public static final String ORDER_SUBMIT_TO_FAST = "操作太快了，请稍后再试";

    public static final String SECKILL_STOCK_EMPTY = "秒杀商品已售罄";
    public static final String SECKILL_ORDER_FAILED = "秒杀下单失败，请重试";


    // ========== 收货地址 ==========
    public static final String ADDRESS_NOT_FOUND = "地址不存在";
    public static final String ADDRESS_NO_PERMISSION = "无权操作此地址";
    public static final String ADDRESS_NO_VIEW_PERMISSION = "无权查看此地址";
    public static final String ADDRESS_NO_EDIT_PERMISSION = "无权修改此地址";
    public static final String ADDRESS_NO_DELETE_PERMISSION = "无权删除此地址";

    // ========== 会员等级 ==========
    public static final String MEMBER_LEVEL_NOT_FOUND = "会员等级不存在";

    // ========== 文件上传 ==========
    public static final String UPLOAD_FAILED = "文件上传失败";
}
