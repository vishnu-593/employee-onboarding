package com.onboarding.provisioning.grpc;

import com.onboarding.grpc.ProvisioningGrpcServiceGrpc;
import com.onboarding.grpc.TriggerProvisioningRequest;
import com.onboarding.grpc.TriggerProvisioningResponse;
import com.onboarding.provisioning.service.ProvisioningService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class ProvisioningGrpcServer extends ProvisioningGrpcServiceGrpc.ProvisioningGrpcServiceImplBase {

    private final ProvisioningService provisioningService;

    @Override
    public void triggerProvisioning(TriggerProvisioningRequest request,
                                     StreamObserver<TriggerProvisioningResponse> responseObserver) {
        log.info("[gRPC] TriggerProvisioning received for employeeId={} department={}",
                request.getEmployeeId(), request.getDepartment());
        try {
            provisioningService.provisionEmployee(
                    request.getEmployeeId(),
                    request.getDepartment(),
                    request.getName(),
                    request.getEmail()
            );
            log.info("[gRPC] Provisioning triggered for employeeId={}", request.getEmployeeId());
            responseObserver.onNext(TriggerProvisioningResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Provisioning triggered via gRPC")
                    .build());
        } catch (Exception e) {
            log.error("[gRPC] TriggerProvisioning failed for employeeId={}: {}", request.getEmployeeId(), e.getMessage());
            responseObserver.onNext(TriggerProvisioningResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Failed: " + e.getMessage())
                    .build());
        }
        responseObserver.onCompleted();
    }
}
