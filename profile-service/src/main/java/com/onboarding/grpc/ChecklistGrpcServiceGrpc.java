package com.onboarding.grpc;

import static io.grpc.MethodDescriptor.generateFullMethodName;

/**
 */
@javax.annotation.Generated(
    value = "by gRPC proto compiler (version 1.60.0)",
    comments = "Source: checklist.proto")
@io.grpc.stub.annotations.GrpcGenerated
public final class ChecklistGrpcServiceGrpc {

  private ChecklistGrpcServiceGrpc() {}

  public static final java.lang.String SERVICE_NAME = "checklist.ChecklistGrpcService";

  // Static method descriptors that strictly reflect the proto.
  private static volatile io.grpc.MethodDescriptor<com.onboarding.grpc.GenerateChecklistRequest,
      com.onboarding.grpc.GenerateChecklistResponse> getGenerateChecklistMethod;

  @io.grpc.stub.annotations.RpcMethod(
      fullMethodName = SERVICE_NAME + '/' + "GenerateChecklist",
      requestType = com.onboarding.grpc.GenerateChecklistRequest.class,
      responseType = com.onboarding.grpc.GenerateChecklistResponse.class,
      methodType = io.grpc.MethodDescriptor.MethodType.UNARY)
  public static io.grpc.MethodDescriptor<com.onboarding.grpc.GenerateChecklistRequest,
      com.onboarding.grpc.GenerateChecklistResponse> getGenerateChecklistMethod() {
    io.grpc.MethodDescriptor<com.onboarding.grpc.GenerateChecklistRequest, com.onboarding.grpc.GenerateChecklistResponse> getGenerateChecklistMethod;
    if ((getGenerateChecklistMethod = ChecklistGrpcServiceGrpc.getGenerateChecklistMethod) == null) {
      synchronized (ChecklistGrpcServiceGrpc.class) {
        if ((getGenerateChecklistMethod = ChecklistGrpcServiceGrpc.getGenerateChecklistMethod) == null) {
          ChecklistGrpcServiceGrpc.getGenerateChecklistMethod = getGenerateChecklistMethod =
              io.grpc.MethodDescriptor.<com.onboarding.grpc.GenerateChecklistRequest, com.onboarding.grpc.GenerateChecklistResponse>newBuilder()
              .setType(io.grpc.MethodDescriptor.MethodType.UNARY)
              .setFullMethodName(generateFullMethodName(SERVICE_NAME, "GenerateChecklist"))
              .setSampledToLocalTracing(true)
              .setRequestMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.onboarding.grpc.GenerateChecklistRequest.getDefaultInstance()))
              .setResponseMarshaller(io.grpc.protobuf.ProtoUtils.marshaller(
                  com.onboarding.grpc.GenerateChecklistResponse.getDefaultInstance()))
              .setSchemaDescriptor(new ChecklistGrpcServiceMethodDescriptorSupplier("GenerateChecklist"))
              .build();
        }
      }
    }
    return getGenerateChecklistMethod;
  }

  /**
   * Creates a new async stub that supports all call types for the service
   */
  public static ChecklistGrpcServiceStub newStub(io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ChecklistGrpcServiceStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ChecklistGrpcServiceStub>() {
        @java.lang.Override
        public ChecklistGrpcServiceStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ChecklistGrpcServiceStub(channel, callOptions);
        }
      };
    return ChecklistGrpcServiceStub.newStub(factory, channel);
  }

  /**
   * Creates a new blocking-style stub that supports unary and streaming output calls on the service
   */
  public static ChecklistGrpcServiceBlockingStub newBlockingStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ChecklistGrpcServiceBlockingStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ChecklistGrpcServiceBlockingStub>() {
        @java.lang.Override
        public ChecklistGrpcServiceBlockingStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ChecklistGrpcServiceBlockingStub(channel, callOptions);
        }
      };
    return ChecklistGrpcServiceBlockingStub.newStub(factory, channel);
  }

  /**
   * Creates a new ListenableFuture-style stub that supports unary calls on the service
   */
  public static ChecklistGrpcServiceFutureStub newFutureStub(
      io.grpc.Channel channel) {
    io.grpc.stub.AbstractStub.StubFactory<ChecklistGrpcServiceFutureStub> factory =
      new io.grpc.stub.AbstractStub.StubFactory<ChecklistGrpcServiceFutureStub>() {
        @java.lang.Override
        public ChecklistGrpcServiceFutureStub newStub(io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
          return new ChecklistGrpcServiceFutureStub(channel, callOptions);
        }
      };
    return ChecklistGrpcServiceFutureStub.newStub(factory, channel);
  }

  /**
   */
  public interface AsyncService {

    /**
     */
    default void generateChecklist(com.onboarding.grpc.GenerateChecklistRequest request,
        io.grpc.stub.StreamObserver<com.onboarding.grpc.GenerateChecklistResponse> responseObserver) {
      io.grpc.stub.ServerCalls.asyncUnimplementedUnaryCall(getGenerateChecklistMethod(), responseObserver);
    }
  }

  /**
   * Base class for the server implementation of the service ChecklistGrpcService.
   */
  public static abstract class ChecklistGrpcServiceImplBase
      implements io.grpc.BindableService, AsyncService {

    @java.lang.Override public final io.grpc.ServerServiceDefinition bindService() {
      return ChecklistGrpcServiceGrpc.bindService(this);
    }
  }

  /**
   * A stub to allow clients to do asynchronous rpc calls to service ChecklistGrpcService.
   */
  public static final class ChecklistGrpcServiceStub
      extends io.grpc.stub.AbstractAsyncStub<ChecklistGrpcServiceStub> {
    private ChecklistGrpcServiceStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ChecklistGrpcServiceStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ChecklistGrpcServiceStub(channel, callOptions);
    }

    /**
     */
    public void generateChecklist(com.onboarding.grpc.GenerateChecklistRequest request,
        io.grpc.stub.StreamObserver<com.onboarding.grpc.GenerateChecklistResponse> responseObserver) {
      io.grpc.stub.ClientCalls.asyncUnaryCall(
          getChannel().newCall(getGenerateChecklistMethod(), getCallOptions()), request, responseObserver);
    }
  }

  /**
   * A stub to allow clients to do synchronous rpc calls to service ChecklistGrpcService.
   */
  public static final class ChecklistGrpcServiceBlockingStub
      extends io.grpc.stub.AbstractBlockingStub<ChecklistGrpcServiceBlockingStub> {
    private ChecklistGrpcServiceBlockingStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ChecklistGrpcServiceBlockingStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ChecklistGrpcServiceBlockingStub(channel, callOptions);
    }

    /**
     */
    public com.onboarding.grpc.GenerateChecklistResponse generateChecklist(com.onboarding.grpc.GenerateChecklistRequest request) {
      return io.grpc.stub.ClientCalls.blockingUnaryCall(
          getChannel(), getGenerateChecklistMethod(), getCallOptions(), request);
    }
  }

  /**
   * A stub to allow clients to do ListenableFuture-style rpc calls to service ChecklistGrpcService.
   */
  public static final class ChecklistGrpcServiceFutureStub
      extends io.grpc.stub.AbstractFutureStub<ChecklistGrpcServiceFutureStub> {
    private ChecklistGrpcServiceFutureStub(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      super(channel, callOptions);
    }

    @java.lang.Override
    protected ChecklistGrpcServiceFutureStub build(
        io.grpc.Channel channel, io.grpc.CallOptions callOptions) {
      return new ChecklistGrpcServiceFutureStub(channel, callOptions);
    }

    /**
     */
    public com.google.common.util.concurrent.ListenableFuture<com.onboarding.grpc.GenerateChecklistResponse> generateChecklist(
        com.onboarding.grpc.GenerateChecklistRequest request) {
      return io.grpc.stub.ClientCalls.futureUnaryCall(
          getChannel().newCall(getGenerateChecklistMethod(), getCallOptions()), request);
    }
  }

  private static final int METHODID_GENERATE_CHECKLIST = 0;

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
        case METHODID_GENERATE_CHECKLIST:
          serviceImpl.generateChecklist((com.onboarding.grpc.GenerateChecklistRequest) request,
              (io.grpc.stub.StreamObserver<com.onboarding.grpc.GenerateChecklistResponse>) responseObserver);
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
          getGenerateChecklistMethod(),
          io.grpc.stub.ServerCalls.asyncUnaryCall(
            new MethodHandlers<
              com.onboarding.grpc.GenerateChecklistRequest,
              com.onboarding.grpc.GenerateChecklistResponse>(
                service, METHODID_GENERATE_CHECKLIST)))
        .build();
  }

  private static abstract class ChecklistGrpcServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoFileDescriptorSupplier, io.grpc.protobuf.ProtoServiceDescriptorSupplier {
    ChecklistGrpcServiceBaseDescriptorSupplier() {}

    @java.lang.Override
    public com.google.protobuf.Descriptors.FileDescriptor getFileDescriptor() {
      return com.onboarding.grpc.ChecklistProto.getDescriptor();
    }

    @java.lang.Override
    public com.google.protobuf.Descriptors.ServiceDescriptor getServiceDescriptor() {
      return getFileDescriptor().findServiceByName("ChecklistGrpcService");
    }
  }

  private static final class ChecklistGrpcServiceFileDescriptorSupplier
      extends ChecklistGrpcServiceBaseDescriptorSupplier {
    ChecklistGrpcServiceFileDescriptorSupplier() {}
  }

  private static final class ChecklistGrpcServiceMethodDescriptorSupplier
      extends ChecklistGrpcServiceBaseDescriptorSupplier
      implements io.grpc.protobuf.ProtoMethodDescriptorSupplier {
    private final java.lang.String methodName;

    ChecklistGrpcServiceMethodDescriptorSupplier(java.lang.String methodName) {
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
      synchronized (ChecklistGrpcServiceGrpc.class) {
        result = serviceDescriptor;
        if (result == null) {
          serviceDescriptor = result = io.grpc.ServiceDescriptor.newBuilder(SERVICE_NAME)
              .setSchemaDescriptor(new ChecklistGrpcServiceFileDescriptorSupplier())
              .addMethod(getGenerateChecklistMethod())
              .build();
        }
      }
    }
    return result;
  }
}
