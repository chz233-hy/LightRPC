package com.chz.lightrpc.provider;

import com.chz.lightrpc.core.RPCServer;
import com.chz.lightrpc.core.handler.RPCServerHandler;
import com.chz.lightrpc.provider.service.impl.PayServiceImpl;

public class Main {
    public static void main(String[] args) throws Exception {
        RPCServer rpcServer = new RPCServer(20010);
        RPCServerHandler rpcServerHandler = new RPCServerHandler();
        rpcServerHandler.registerService("com.chz.lightrpc.openapi.provider.PayService", new PayServiceImpl());
        rpcServer.run(rpcServerHandler);
    }
}