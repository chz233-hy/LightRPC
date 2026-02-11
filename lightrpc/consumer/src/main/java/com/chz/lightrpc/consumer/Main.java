package com.chz.lightrpc.consumer;

import com.chz.lightrpc.consumer.service.impl.OrderServiceImpl;
import com.chz.lightrpc.core.proxy.ProxyFactory;
import com.chz.lightrpc.openapi.provider.PayService;

public class Main {

    public static void main(String[] args) {
        ProxyFactory proxyFactory = new ProxyFactory();

        // 通过 LightRpc 创建PayService的代理对象
        PayService payService = proxyFactory.createProxy(PayService.class);

        // 使用代理对象
        OrderServiceImpl orderService = new OrderServiceImpl();
        orderService.setPayService(payService); // 通过setter注入

        orderService.createOrder(100L);
    }
}