package com.chz.lightrpc.core.common;

import java.io.Serializable;

/**
 * RPC响应对象
 * 用于封装服务端返回的调用结果，包含响应状态和数据
 * 
 * @author LightRPC
 * @version 1.0
 */
public class RPCResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 请求唯一标识，与RPCRequest的requestId对应
     */
    private String requestId;

    /**
     * 响应状态码：200-成功，其他-失败
     */
    private int code;

    /**
     * 响应状态消息
     */
    private String message;

    /**
     * 方法执行结果数据
     */
    private Object data;

    /**
     * 错误信息（如果有）
     */
    private String error;

    /**
     * 成功状态码
     */
    public static final int SUCCESS_CODE = 200;

    /**
     * 失败状态码
     */
    public static final int ERROR_CODE = 500;

    /**
     * 默认构造函数
     */
    public RPCResponse() {
        this.code = SUCCESS_CODE;
        this.message = "success";
    }

    /**
     * 创建成功响应
     * @param requestId 请求ID
     * @param data 响应数据
     * @return RPCResponse实例
     */
    public static RPCResponse success(String requestId, Object data) {
        RPCResponse response = new RPCResponse();
        response.setRequestId(requestId);
        response.setData(data);
        return response;
    }

    /**
     * 创建失败响应
     * @param requestId 请求ID
     * @param error 错误信息
     * @return RPCResponse实例
     */
    public static RPCResponse error(String requestId, String error) {
        RPCResponse response = new RPCResponse();
        response.setRequestId(requestId);
        response.setCode(ERROR_CODE);
        response.setMessage("error");
        response.setError(error);
        return response;
    }

    /**
     * 判断响应是否成功
     * @return true-成功，false-失败
     */
    public boolean isSuccess() {
        return this.code == SUCCESS_CODE;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    @Override
    public String toString() {
        return "RPCResponse{" +
                "requestId='" + requestId + '\'' +
                ", code=" + code +
                ", message='" + message + '\'' +
                ", data=" + data +
                ", error='" + error + '\'' +
                '}';
    }
}