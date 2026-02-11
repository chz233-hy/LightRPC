package com.chz.lightrpc.core.handler;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.chz.lightrpc.core.common.RPCRequest;
import com.chz.lightrpc.core.common.RPCResponse;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

/**
 * RPC服务端处理器
 * 负责接收客户端请求，调用本地服务方法，返回响应结果
 */
public class RPCServerHandler extends SimpleChannelInboundHandler<RPCRequest> {

    /**
     * 服务注册表：接口名 -> 服务实现实例
     */
    private final Map<String, Object> serviceRegistry = new ConcurrentHashMap<>();

    public RPCServerHandler() {
        // 注册服务实例（实际项目中应该通过配置或扫描方式注册）
        // registerService("com.example.UserService", new UserServiceImpl());
    }

    /**
     * 注册服务
     * 
     * @param interfaceName   接口全限定名
     * @param serviceInstance 服务实现实例
     */
    public void registerService(String interfaceName, Object serviceInstance) {
        serviceRegistry.put(interfaceName, serviceInstance);
    }

    @Override
    protected void messageReceived(ChannelHandlerContext ctx, RPCRequest request) throws Exception {
        System.out.println("服务端收到请求: " + request);
        try {
            RPCResponse response = handleRequest(request);
            System.out.println("服务端发送响应: " + response);
            ctx.writeAndFlush(response);
        } catch (Exception e) {
            System.err.println("处理请求失败: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 处理RPC请求
     * 
     * @param request RPC请求
     * @return RPC响应
     */
    private RPCResponse handleRequest(RPCRequest request) {
        try {
            // 1. 根据接口名获取服务实例
            Object serviceInstance = serviceRegistry.get(request.getInterfaceName());
            if (serviceInstance == null) {
                return RPCResponse.error(request.getRequestId(),
                        "服务未注册: " + request.getInterfaceName());
            }

            // 2. 根据方法名和参数类型获取方法
            Method method = findMethod(serviceInstance.getClass(),
                    request.getMethodName(), request.getParameterTypes());
            if (method == null) {
                return RPCResponse.error(request.getRequestId(),
                        "方法未找到: " + request.getMethodName());
            }

            // 3. 调用方法（需要参数类型转换）
            Object[] convertedArgs = convertArguments(method.getParameterTypes(), request.getArgs());
            Object result = method.invoke(serviceInstance, convertedArgs);

            // 4. 返回成功响应
            return RPCResponse.success(request.getRequestId(), result);

        } catch (Exception e) {
            return RPCResponse.error(request.getRequestId(),
                    "方法调用失败: " + e.getMessage());
        }
    }

    /**
     * 根据方法名和参数类型查找方法
     * 
     * @param clazz          服务类
     * @param methodName     方法名
     * @param parameterTypes 参数类型数组
     * @return Method对象，未找到返回null
     */
    private Method findMethod(Class<?> clazz, String methodName, Class<?>[] parameterTypes) {
        try {
            return clazz.getMethod(methodName, parameterTypes);
        } catch (NoSuchMethodException e) {
            // 尝试查找所有方法（包括public方法）
            Method[] methods = clazz.getMethods();
            for (Method method : methods) {
                if (method.getName().equals(methodName) &&
                        isParameterTypesMatch(method.getParameterTypes(), parameterTypes)) {
                    return method;
                }
            }
            return null;
        }
    }

    /**
     * 检查参数类型是否匹配
     */
    private boolean isParameterTypesMatch(Class<?>[] methodParamTypes, Class<?>[] requestParamTypes) {
        if (methodParamTypes.length != requestParamTypes.length) {
            return false;
        }

        for (int i = 0; i < methodParamTypes.length; i++) {
            if (!methodParamTypes[i].isAssignableFrom(requestParamTypes[i])) {
                return false;
            }
        }
        return true;
    }

    /**
     * 转换参数类型
     * @param parameterTypes 目标参数类型
     * @param args 原始参数值
     * @return 转换后的参数数组
     */
    private Object[] convertArguments(Class<?>[] parameterTypes, Object[] args) {
        if (parameterTypes == null || args == null) {
            return args;
        }
        
        Object[] convertedArgs = new Object[args.length];
        for (int i = 0; i < parameterTypes.length; i++) {
            if (args[i] != null) {
                convertedArgs[i] = convertArgument(parameterTypes[i], args[i]);
            } else {
                convertedArgs[i] = null;
            }
        }
        return convertedArgs;
    }

    /**
     * 转换单个参数类型
     * @param targetType 目标类型
     * @param value 原始值
     * @return 转换后的值
     */
    private Object convertArgument(Class<?> targetType, Object value) {
        if (value == null) {
            return null;
        }
        
        // 如果类型已经匹配，直接返回
        if (targetType.isInstance(value)) {
            return value;
        }
        
        // 类型转换
        if (value instanceof String) {
            String strValue = (String) value;
            
            if (targetType == String.class) {
                return strValue;
            } else if (targetType == Integer.class || targetType == int.class) {
                return Integer.parseInt(strValue);
            } else if (targetType == Long.class || targetType == long.class) {
                return Long.parseLong(strValue);
            } else if (targetType == Double.class || targetType == double.class) {
                return Double.parseDouble(strValue);
            } else if (targetType == Float.class || targetType == float.class) {
                return Float.parseFloat(strValue);
            } else if (targetType == Boolean.class || targetType == boolean.class) {
                return Boolean.parseBoolean(strValue);
            } else if (targetType == Short.class || targetType == short.class) {
                return Short.parseShort(strValue);
            } else if (targetType == Byte.class || targetType == byte.class) {
                return Byte.parseByte(strValue);
            } else if (targetType == Character.class || targetType == char.class) {
                return strValue.charAt(0);
            }
        }
        
        // 无法转换，尝试直接赋值
        return value;
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        System.err.println("服务端异常: " + cause.getMessage());
        cause.printStackTrace();
        ctx.close();
    }
}
