package com.chz.lightrpc.core.codec;

import com.chz.lightrpc.core.common.RPCRequest;
import com.chz.lightrpc.core.common.RPCResponse;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * InBound 处理器，将字节流转换为 Java Object
 */
public class RPCDecoder extends ByteToMessageDecoder {

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        // 由于Pipeline中有LengthFieldBasedFrameDecoder，
        // 传到这里的数据已经是完整的消息，不需要再次检查长度
        if (in.readableBytes() == 0) {
            System.out.println("RPCDecoder: 收到空消息");
            return; // 空消息，直接返回
        }
        
        System.out.println("RPCDecoder: 收到数据，长度: " + in.readableBytes());
        
        // 读取完整消息数据
        byte[] bytes = new byte[in.readableBytes()];
        in.readBytes(bytes);
        
        String str = new String(bytes, StandardCharsets.UTF_8);
        System.out.println("解码器收到数据: " + str);
        
        if (str.startsWith("REQUEST:")) {
            // 这是RPCRequest
            Object request = deserializeRequest(bytes);
            System.out.println("RPCDecoder: 解析出Request: " + request);
            out.add(request);
        } else if (str.startsWith("RESPONSE:")) {
            // 这是RPCResponse
            Object response = deserializeResponse(bytes);
            System.out.println("RPCDecoder: 解析出Response: " + response);
            out.add(response);
        } else {
            throw new RuntimeException("未知的消息格式: " + str);
        }
        
        System.out.println("RPCDecoder: 解码完成，传递给下一个处理器");
    }

    private RPCRequest deserializeRequest(byte[] bytes) {
        try {
            String str = new String(bytes, StandardCharsets.UTF_8);
            // 移除REQUEST:前缀
            if (str.startsWith("REQUEST:")) {
                str = str.substring(8);
            }
            String[] parts = str.split("\\|");
            
            RPCRequest request = new RPCRequest();
            if (parts.length >= 1) request.setRequestId(parts[0]);
            if (parts.length >= 2) request.setInterfaceName(parts[1]);
            if (parts.length >= 3) request.setMethodName(parts[2]);
            if (parts.length >= 4 && !parts[3].isEmpty()) {
                String[] paramTypes = parts[3].split(",");
                Class<?>[] parameterTypes = new Class<?>[paramTypes.length];
                for (int i = 0; i < paramTypes.length; i++) {
                    if (!paramTypes[i].isEmpty()) {
                        parameterTypes[i] = Class.forName(paramTypes[i]);
                    }
                }
                request.setParameterTypes(parameterTypes);
            }
            if (parts.length >= 5 && !parts[4].isEmpty()) {
                String[] argStrings = parts[4].split(",");
                // 先作为String数组传递，在服务端进行类型转换
                request.setArgs(argStrings);
            }
            
            return request;
        } catch (Exception e) {
            throw new RuntimeException("RPCRequest反序列化失败", e);
        }
    }

    private RPCResponse deserializeResponse(byte[] bytes) {
        try {
            String str = new String(bytes, StandardCharsets.UTF_8);
            // 移除RESPONSE:前缀
            if (str.startsWith("RESPONSE:")) {
                str = str.substring(9);
            }
            String[] parts = str.split("\\|");
            
            RPCResponse response = new RPCResponse();
            if (parts.length >= 1) response.setRequestId(parts[0]);
            if (parts.length >= 2) {
                if ("SUCCESS".equals(parts[1])) {
                    response.setCode(RPCResponse.SUCCESS_CODE);
                    if (parts.length >= 3) {
                        response.setData(parts[2]);
                    }
                } else if ("ERROR".equals(parts[1])) {
                    response.setCode(RPCResponse.ERROR_CODE);
                    if (parts.length >= 3) {
                        response.setError(parts[2]);
                    }
                }
            }
            
            return response;
        } catch (Exception e) {
            throw new RuntimeException("RPCResponse反序列化失败", e);
        }
    }
}