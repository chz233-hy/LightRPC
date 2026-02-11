package com.chz.lightrpc.core.common;

import java.io.Serializable;
import java.util.Arrays;

/**
 * RPC请求对象
 * 用于封装客户端发起的远程方法调用请求，包含服务调用所需的所有信息
 */
public class RPCRequest implements Serializable {

    /**
     * 请求 ID
     */
    private String requestId;

    /**
     * 服务接口全限定名，如：com.example.UserService
     */
    private String interfaceName;

    /**
     * 要调用的方法名
     */
    private String methodName;

    /**
     * 方法参数类型数组，用于服务端准确匹配重载方法
     */
    private Class<?>[] parameterTypes;

    /**
     * 方法参数值数组
     */
    private Object[] args;

    /**
     * 调用超时时间（毫秒）
     */
    private long timeout;

    public RPCRequest() {
        this.timeout = 5000; // 默认5秒超时
    }

    public RPCRequest(String requestId, String interfaceName, String methodName, Class<?>[] parameterTypes, Object[] args) {
        this.requestId = requestId;
        this.interfaceName = interfaceName;
        this.methodName = methodName;
        this.parameterTypes = parameterTypes;
        this.args = args;
        this.timeout = 5000;
    }

    public RPCRequest(String requestId, String interfaceName, String methodName, Class<?>[] parameterTypes, Object[] args, long timeout) {
        this.requestId = requestId;
        this.interfaceName = interfaceName;
        this.methodName = methodName;
        this.parameterTypes = parameterTypes;
        this.args = args;
        this.timeout = timeout;
    }

    public String getInterfaceName() {
        return interfaceName;
    }

    public void setInterfaceName(String interfaceName) {
        this.interfaceName = interfaceName;
    }

    public String getMethodName() {
        return methodName;
    }

    public void setMethodName(String methodName) {
        this.methodName = methodName;
    }

    public Class<?>[] getParameterTypes() {
        return parameterTypes;
    }

    public void setParameterTypes(Class<?>[] parameterTypes) {
        this.parameterTypes = parameterTypes;
    }

    public Object[] getArgs() {
        return args;
    }

    public void setArgs(Object[] args) {
        this.args = args;
    }

    public long getTimeout() {
        return timeout;
    }

    public void setTimeout(long timeout) {
        this.timeout = timeout;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    @Override
    public String toString() {
        return "RPCRequest [requestId=" + requestId + ", interfaceName=" + interfaceName + ", methodName=" + methodName
                + ", parameterTypes=" + Arrays.toString(parameterTypes) + ", args=" + Arrays.toString(args) 
                + ", timeout=" + timeout + "]";
    }

}
