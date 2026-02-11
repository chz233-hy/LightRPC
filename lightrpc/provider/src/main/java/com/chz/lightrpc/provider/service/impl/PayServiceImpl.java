package com.chz.lightrpc.provider.service.impl;

import com.chz.lightrpc.provider.service.PayService;

public class PayServiceImpl implements PayService {

    @Override
    public String pay(Long orderId) {
        return "订单：" + orderId + "\t支付成功...";
    }

    @Override
    public String self() {
        return "不对外暴露的api";
    }

}
