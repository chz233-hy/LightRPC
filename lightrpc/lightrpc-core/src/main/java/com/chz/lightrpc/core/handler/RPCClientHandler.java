package com.chz.lightrpc.core.handler;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import com.chz.lightrpc.core.common.RPCResponse;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RPC客户端处理器
 * 负责处理服务端响应，将响应关联到对应的请求Future
 */
public class RPCClientHandler extends SimpleChannelInboundHandler<RPCResponse> {

    /**
     * 存储等待响应的请求Future
     * Key: requestId, Value: CompletableFuture<RPCResponse>
     */
    private final ConcurrentHashMap<String, CompletableFuture<RPCResponse>> pendingRequests = new ConcurrentHashMap<>();

    /**
     * 发送请求时注册Future
     * @param requestId 请求ID
     * @param future 对应的Future
     */
    public void registerFuture(String requestId, CompletableFuture<RPCResponse> future) {
        pendingRequests.put(requestId, future);
    }

    /**
     * 移除已完成的请求Future
     * @param requestId 请求ID
     */
    public void removeFuture(String requestId) {
        pendingRequests.remove(requestId);
    }

    @Override
    protected void messageReceived(ChannelHandlerContext ctx, RPCResponse response) throws Exception {
        System.out.println("客户端收到响应: " + response);
        String requestId = response.getRequestId();
        CompletableFuture<RPCResponse> future = pendingRequests.remove(requestId);
        
        if (future != null) {
            if (response.getError() != null) {
                future.completeExceptionally(new RuntimeException(response.getError()));
            } else {
                // 叫醒等待的线程
                future.complete(response);
            }
        } else {
            System.err.println("No pending request found for requestId: " + requestId);
        }
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        System.err.println("Client handler exception: " + cause.getMessage());
        cause.printStackTrace();
        ctx.close();
    }

    
}
