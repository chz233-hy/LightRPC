package com.chz.lightrpc.core;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import com.chz.lightrpc.core.common.RPCRequest;
import com.chz.lightrpc.core.common.RPCResponse;
import com.chz.lightrpc.core.handler.RPCClientHandler;
import com.chz.lightrpc.core.codec.RPCDecoder;
import com.chz.lightrpc.core.codec.RPCEncoder;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.codec.LengthFieldPrepender;
import io.netty.handler.timeout.IdleStateHandler;
import io.netty.handler.timeout.TimeoutException;

public class RPCClient {

    private Channel channel;
    private RPCClientHandler handler;

    private EventLoopGroup workerGroup;

    public void start(String host, int port) throws InterruptedException, UnknownHostException {
        workerGroup = new NioEventLoopGroup();
        handler = new RPCClientHandler();
        
        try {
            Bootstrap bootstrap = new Bootstrap();
            bootstrap.group(workerGroup)
                    .channel(NioSocketChannel.class)
                    .option(ChannelOption.SO_KEEPALIVE, true)
                    .option(ChannelOption.TCP_NODELAY, true)
                    .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 5000)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline()
                                    // 空闲检测
                                    .addLast(new IdleStateHandler(0, 0, 60, TimeUnit.SECONDS))
                                    // 粘包半包处理
                                    .addLast(new LengthFieldBasedFrameDecoder(65536, 0, 4, 0, 4))
                                    .addLast(new LengthFieldPrepender(4))
                                    // 序列化编解码器
                                    .addLast(new RPCEncoder())
                                    .addLast(new RPCDecoder())
                                    // 客户端处理器
                                    .addLast(handler);
                        }
                    });
            
            ChannelFuture channelFuture = bootstrap.connect(InetAddress.getByName(host), port);
            channel = channelFuture.sync().channel();
            System.out.println("RPC客户端连接成功: " + host + ":" + port);
            
        } catch (Exception e) {
            shutdown();
            throw new RuntimeException("RPC客户端连接失败", e);
        }
    }

    public Object send(RPCRequest request) {
        if (channel == null || !channel.isActive()) {
            throw new RuntimeException("RPC客户端未连接");
        }
        
        System.out.println("发送RPC请求: " + request);
        
        CompletableFuture<RPCResponse> future = new CompletableFuture<>();
        handler.registerFuture(request.getRequestId(), future);
        
        // 发送请求
        channel.writeAndFlush(request);
        
        try {
            // 等待响应
            System.out.println("等待响应，超时时间: " + request.getTimeout() + "ms");
            RPCResponse response = future.get(request.getTimeout(), TimeUnit.MILLISECONDS);
            System.out.println("收到响应: " + response);
            
            if (response.isSuccess()) {
                return response.getData();
            } else {
                throw new RuntimeException(response.getError());
            }
        } catch (TimeoutException e) {
            throw new RuntimeException("RPC调用超时，requestId: " + request.getRequestId(), e);
        } catch (Exception e) {
            throw new RuntimeException("RPC调用失败", e);
        } finally {
            handler.removeFuture(request.getRequestId());
        }
    }

    public void close() {
        shutdown();
    }

    private void shutdown() {
        if (channel != null && channel.isActive()) {
            channel.close();
        }
        if (workerGroup != null && !workerGroup.isShutdown()) {
            workerGroup.shutdownGracefully();
        }
    }
}
