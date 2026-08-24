package com.trolmastercard.sexmod.network;

import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.Channel;
import io.netty.channel.ChannelConfig;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelId;
import io.netty.channel.ChannelMetadata;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.ChannelProgressivePromise;
import io.netty.channel.ChannelPromise;
import io.netty.channel.EventLoop;
import io.netty.channel.Channel.Unsafe;
import io.netty.util.Attribute;
import io.netty.util.AttributeKey;
import java.net.SocketAddress;
import net.minecraft.network.EnumPacketDirection;
import net.minecraft.network.NetworkManager;

public class DummyNetworkManager extends NetworkManager {
   public DummyNetworkManager(EnumPacketDirection enumPacketDirection) {
      super(enumPacketDirection);
   }

   public Channel channel() {
      return new Channel() {
         public ChannelId id() {
            return null;
         }

         public EventLoop eventLoop() {
            return null;
         }

         public Channel parent() {
            return null;
         }

         public ChannelConfig config() {
            return null;
         }

         public boolean isOpen() {
            return false;
         }

         public boolean isRegistered() {
            return false;
         }

         public boolean isActive() {
            return false;
         }

         public ChannelMetadata metadata() {
            return null;
         }

         public SocketAddress localAddress() {
            return null;
         }

         public SocketAddress remoteAddress() {
            return null;
         }

         public ChannelFuture closeFuture() {
            return null;
         }

         public boolean isWritable() {
            return false;
         }

         public long bytesBeforeUnwritable() {
            return 0L;
         }

         public long bytesBeforeWritable() {
            return 0L;
         }

         public Unsafe unsafe() {
            return null;
         }

         public ChannelPipeline pipeline() {
            return null;
         }

         public ByteBufAllocator alloc() {
            return null;
         }

         public ChannelPromise newPromise() {
            return null;
         }

         public ChannelProgressivePromise newProgressivePromise() {
            return null;
         }

         public ChannelFuture newSucceededFuture() {
            return null;
         }

         public ChannelFuture newFailedFuture(Throwable attributeKey) {
            return null;
         }

         public ChannelPromise voidPromise() {
            return null;
         }

         public ChannelFuture bind(SocketAddress attributeKey) {
            return null;
         }

         public ChannelFuture connect(SocketAddress attributeKey) {
            return null;
         }

         public ChannelFuture connect(SocketAddress attributeKey, SocketAddress socketAddress) {
            return null;
         }

         public ChannelFuture disconnect() {
            return null;
         }

         public ChannelFuture close() {
            return null;
         }

         public ChannelFuture deregister() {
            return null;
         }

         public ChannelFuture bind(SocketAddress attributeKey, ChannelPromise socketAddress) {
            return null;
         }

         public ChannelFuture connect(SocketAddress attributeKey, ChannelPromise socketAddress) {
            return null;
         }

         public ChannelFuture connect(SocketAddress attributeKey, SocketAddress socketAddress, ChannelPromise channelPromise) {
            return null;
         }

         public ChannelFuture disconnect(ChannelPromise attributeKey) {
            return null;
         }

         public ChannelFuture close(ChannelPromise attributeKey) {
            return null;
         }

         public ChannelFuture deregister(ChannelPromise attributeKey) {
            return null;
         }

         public Channel read() {
            return null;
         }

         public ChannelFuture write(Object attributeKey) {
            return null;
         }

         public ChannelFuture write(Object attributeKey, ChannelPromise socketAddress) {
            return null;
         }

         public Channel flush() {
            return null;
         }

         public ChannelFuture writeAndFlush(Object attributeKey, ChannelPromise socketAddress) {
            return null;
         }

         public ChannelFuture writeAndFlush(Object attributeKey) {
            return null;
         }

         public <T> Attribute<T> attr(AttributeKey<T> attributeKey) {
            return new Attribute<T>() {
               public T setIfAbsent(T attributeKey) {
                  return null;
               }

               public T getAndSet(T attributeKey) {
                  return null;
               }

               public AttributeKey<T> key() {
                  return null;
               }

               public T getAndRemove() {
                  return null;
               }

               public void remove() {
               }

               public T get() {
                  return null;
               }

               public boolean compareAndSet(T attributeKey, T socketAddress) {
                  return false;
               }

               public void set(T attributeKey) {
               }
            };
         }

         public <T> boolean hasAttr(AttributeKey<T> attributeKey) {
            return false;
         }

         public int compareTo(Channel attributeKey) {
            return 0;
         }
      };
   }
}
