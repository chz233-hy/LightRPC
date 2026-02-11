package com.chz.lightrpc.core.codec;

import com.chz.lightrpc.core.common.RPCRequest;
import com.chz.lightrpc.core.common.RPCResponse;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;

import java.util.List;

/**
 *  OutBound 通用编码器：支持编码RPCRequest和RPCResponse
 */
public class RPCEncoder extends MessageToMessageEncoder<Object> {

    @Override
    protected void encode(ChannelHandlerContext ctx, Object msg, List<Object> out) throws Exception {
        if (msg == null) {
            return;
        }

        byte[] data;
        if (msg instanceof RPCRequest) {
            data = serializeRequest((RPCRequest) msg);
            System.out.println("RPCEncoder: 编码Request，数据长度: " + data.length);
        } else if (msg instanceof RPCResponse) {
            data = serializeResponse((RPCResponse) msg);
            System.out.println("RPCEncoder: 编码Response，数据长度: " + data.length);
        } else {
            throw new IllegalArgumentException("Unsupported message type: " + msg.getClass());
        }

        ByteBuf buf = ctx.alloc().buffer(data.length);
        buf.writeBytes(data);
        out.add(buf);
        
        System.out.println("RPCEncoder: 编码完成，传递给下一个处理器");
    }

    private byte[] serializeRequest(RPCRequest request) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("REQUEST:").append(request.getRequestId()).append("|");
            sb.append(request.getInterfaceName()).append("|");
            sb.append(request.getMethodName()).append("|");
            if (request.getParameterTypes() != null) {
                for (Class<?> paramType : request.getParameterTypes()) {
                    sb.append(paramType.getName()).append(",");
                }
            }
            sb.append("|");
            if (request.getArgs() != null) {
                for (Object arg : request.getArgs()) {
                    sb.append(arg != null ? arg.toString() : "null").append(",");
                }
            }
            String result = sb.toString();
            System.out.println("编码Request: " + result);
            return result.getBytes("UTF-8");
        } catch (Exception e) {
            throw new RuntimeException("RPCRequest序列化失败", e);
        }
    }

    private byte[] serializeResponse(RPCResponse response) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append("RESPONSE:").append(response.getRequestId()).append("|");
            if (response.isSuccess()) {
                sb.append("SUCCESS|").append(String.valueOf(response.getData()));
            } else {
                sb.append("ERROR|").append(response.getError());
            }
            String result = sb.toString();
            System.out.println("编码Response: " + result);
            return result.getBytes("UTF-8");
        } catch (Exception e) {
            throw new RuntimeException("RPCResponse序列化失败", e);
        }
    }
}