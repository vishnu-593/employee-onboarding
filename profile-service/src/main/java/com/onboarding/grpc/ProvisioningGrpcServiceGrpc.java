package com.onboarding.grpc;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.60.0)",
    comments = "Source: provisioning.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class ProvisioningGrpcServiceGrpc {

  private ProvisioningGrpcServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME = "provisioning.ProvisioningGrpcService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.onboarding.grpc.TriggerProvisioningRequest,
      com.onboarding.grpc.TriggerProvisioningResponse> getTriggerProvisioningMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "TriggerProvisioning",
      requestType = com.onboarding.grpc.TriggerProvisioningRequest.class,
      responseType = com.onboarding.grpc.TriggerProvisioningResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.onboarding.grpc.TriggerProvisioningRequest,
      com.onboarding.grpc.TriggerProvisioningResponse> getTriggerProvisioningMethod() {
    io.grpc.MethodDescriptor<com.onboarding.grpc.TriggerProvisioningRequest, com.onboarding.grpc.TriggerProvisioningResponse> getTriggerProvisioningMethod;
    if ((getTriggerProvisioningMethod = ProvisioningGrpcServiceGrpc.getTriggerProvisioningMethod) == null) {
      synchronized (ProvisioningGrpcServiceGrpc.class) {
        if ((getTriggerProvisioningMethod = ProvisioningGrpcServiceGrpc.getTriggerProvisioningMethod) == null) {
          ProvisioningGrpcServiceGrpc.getTriggerProvisioningMethod = getTriggerProvisioningMethod =
              io.grpc.MethodDescriptor.<com.onboarding.grpc.TriggerProvisioningRequest, com.onboarding.grpc.TriggerProvisioningResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "TriggerProvisioning"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.onboarding.grpc.TriggerProvisioningRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.onboarding.grpc.TriggerProvisioningResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ProvisioningGrpcServiceMethodDescriptorSupplier("TriggerProvisioning"))
              .build();
        }
      }
    }
    return getTriggerProvisioningMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static ProvisioningGrpcServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ProvisioningGrpcServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ProvisioningGrpcServiceStub>() {
        @java.lang.Override
        public ProvisioningGrpcServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ProvisioningGrpcServiceStub(channel, callOptions);
        }
      };
    return ProvisioningGrpcServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static ProvisioningGrpcServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ProvisioningGrpcServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ProvisioningGrpcServiceBlockingStub>() {
        @java.lang.Override
        public ProvisioningGrpcServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ProvisioningGrpcServiceBlockingStub(channel, callOptions);
        }
      };
    return ProvisioningGrpcServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static ProvisioningGrpcServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ProvisioningGrpcServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ProvisioningGrpcServiceFutureStub>() {
        @java.lang.Override
        public ProvisioningGrpcServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ProvisioningGrpcServiceFutureStub(channel, callOptions);
        }
      };
    return ProvisioningGrpcServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void triggerProvisioning(com.onboarding.grpc.TriggerProvisioningRequest request,
        io.grpc.stub.StreamObserver<com.onboarding.grpc.TriggerProvisioningResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getTriggerProvisioningMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service ProvisioningGrpcService.
   */
  public static abstract class ProvisioningGrpcServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return ProvisioningGrpcServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service ProvisioningGrpcService.
   */
  public static final class ProvisioningGrpcServiceStub
      extends io.grpc.stub.AbstractAsyncStub<ProvisioningGrpcServiceStub> {
    private ProvisioningGrpcServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ProvisioningGrpcServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ProvisioningGrpcServiceStub(channel, callOptions);
    }

    /**
     */
    public void triggerProvisioning(com.onboarding.grpc.TriggerProvisioningRequest request,
        io.grpc.stub.StreamObserver<com.onboarding.grpc.TriggerProvisioningResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getTriggerProvisioningMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service ProvisioningGrpcService.
   */
  public static final class ProvisioningGrpcServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<ProvisioningGrpcServiceBlockingStub> {
    private ProvisioningGrpcServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ProvisioningGrpcServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ProvisioningGrpcServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.onboarding.grpc.TriggerProvisioningResponse triggerProvisioning(com.onboarding.grpc.TriggerProvisioningRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getTriggerProvisioningMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service ProvisioningGrpcService.
   */
  public static final class ProvisioningGrpcServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<ProvisioningGrpcServiceFutureStub> {
    private ProvisioningGrpcServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ProvisioningGrpcServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ProvisioningGrpcServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.onboarding.grpc.TriggerProvisioningResponse> triggerProvisioning(
        com.onboarding.grpc.TriggerProvisioningRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getTriggerProvisioningMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_TRIGGER_PROVISIONING = 0;

  private static final class MethodHandlers<Req, Resp> implements
      io.grpc.stub.ServerCalls.UnaryMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ServerStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.ClientStreamingMethod<Req, Resp>,
      io.grpc.stub.ServerCalls.BidiStreamingMethod<Req, Resp> {
    private final AsyncService serviceImpl;
    private final int methodId;

    MethodHandlers(AsyncService serviceImpl, int methodId) {
      this.serviceImpl = serviceImpl;
      this.methodId = methodId;
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public void invoke(Req request, io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        case METHODID_TRIGGER_PROVISIONING:
          serviceImpl.triggerProvisioning((com.onboarding.grpc.TriggerProvisioningRequest) request,
              (io.grpc.stub.StreamObserver<com.onboarding.grpc.TriggerProvisioningResponse>) responseObserver);
          break;
        default:
          throw new AssertionError();
      }
    }

    @java.lang.Override
    @java.lang.SuppressWarnings("unchecked")
    public io.grpc.stub.StreamObserver<Req> invoke(
        io.grpc.stub.StreamObserver<Resp> responseObserver) {
      switch (methodId) {
        default:
          throw new AssertionError();
      }
    }
  }

  public static final io.grpc.ServerServiceDefinition bindService(AsyncService service) {
    return io.grpc.ServerServiceDefinition.builder(getServiceDescriptor())
        .addMethod(
          getTriggerProvisioningMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.onboarding.grpc.TriggerProvisioningRequest,
              com.onboarding.grpc.TriggerProvisioningResponse>(
                service, METHODID_TRIGGER_PROVISIONING)))
        .build();
  }

  private static abstract class ProvisioningGrpcServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    ProvisioningGrpcServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.onboarding.grpc.ProvisioningProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("ProvisioningGrpcService");
    }
  }

  private static final class ProvisioningGrpcServiceFileDescriptorSupplier
      extends ProvisioningGrpcServiceBaseDescriptorSupplier {
    ProvisioningGrpcServiceFileDescriptorSupplier() {}
  }

  private static final class ProvisioningGrpcServiceMethodDescriptorSupplier
      extends ProvisioningGrpcServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    ProvisioningGrpcServiceMethodDescriptorSupplier(java.lang.String methodName) {
      this.methodName = methodName;
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.MethodDescriptor getMethodDescriptor() {
      return getServiceDescriptor().findMethodByName(methodName);
    }
  }

  private static volatile io.grpc.ServiceDescriptor serviceDescriptor;

  public static io.grpc.ServiceDescriptor getServiceDescriptor() {
    io.grpc.ServiceDescriptor result = serviceDescriptor;
    if (result == null) {
      synchronized (ProvisioningGrpcServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new ProvisioningGrpcServiceFileDescriptorSupplier())
              .addMethod(getTriggerProvisioningMethod())
              .build();
        }
      }
    }
    return result;
  }
}
