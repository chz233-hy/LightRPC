package com.chz.lightrpc.core.proxy;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.UUID;

import com.chz.lightrpc.core.RPCClient;
import com.chz.lightrpc.core.common.RPCRequest;

public class ProxyFactory implements InvocationHandler {

    private RPCClient rpcClient;

    /**
     * 根据传递过来的接口创建代理对象
     * @param <T>
     * @param interfaceClass
     * @return
     */
    public <T> T createProxy(Class<T> interfaceClass) {
        Object proxy = Proxy.newProxyInstance(interfaceClass.getClassLoader(), new Class[] { interfaceClass }, this);
        return interfaceClass.cast(proxy);
    }

    /**
     * 将代理对象的参数发送给提供实现的服务端
     */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 懒加载RPC客户端
        if (rpcClient == null) {
            synchronized (this) {
                if (rpcClient == null) {
                    rpcClient = new RPCClient();
                    rpcClient.start("127.0.0.1", 20010);
                }
            }
        }
        
        // 构建 RPC 请求参数
        RPCRequest rpcRequest = new RPCRequest();
        rpcRequest.setRequestId(UUID.randomUUID().toString().replace("-", ""));
        rpcRequest.setInterfaceName(method.getDeclaringClass().getName());
        rpcRequest.setMethodName(method.getName());
        rpcRequest.setParameterTypes(method.getParameterTypes());
        rpcRequest.setArgs(args);
        
        // 发送请求参数
        return rpcClient.send(rpcRequest);
    }

    /**
     * 关闭客户端连接
     */
    public void close() {
        if (rpcClient != null) {
            rpcClient.close();
        }
    }

}
