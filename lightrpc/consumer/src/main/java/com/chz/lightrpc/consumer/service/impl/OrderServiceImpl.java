package com.chz.lightrpc.consumer.service.impl;

import com.chz.lightrpc.consumer.service.OrderService;
import com.chz.lightrpc.openapi.provider.PayService;

public class OrderServiceImpl implements OrderService {

    private PayService payService;

    @Override
    public String createOrder(Long orderId) {
        // 调用远程支付服务接口，进行支付
        String result = payService.pay(orderId);
        System.out.println("支付接口调用结果：" + result);
        return "创建订单";
    }

    public void setPayService(PayService payService) {
        this.payService = payService;
    }

}
