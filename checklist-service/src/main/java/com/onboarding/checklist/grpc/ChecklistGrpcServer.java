package com.onboarding.checklist.grpc;

import com.onboarding.checklist.service.ChecklistService;
import com.onboarding.grpc.ChecklistGrpcServiceGrpc;
import com.onboarding.grpc.GenerateChecklistRequest;
import com.onboarding.grpc.GenerateChecklistResponse;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class ChecklistGrpcServer extends ChecklistGrpcServiceGrpc.ChecklistGrpcServiceImplBase {

    private final ChecklistService checklistService;

    @Override
    public void generateChecklist(GenerateChecklistRequest request,
                                   StreamObserver<GenerateChecklistResponse> responseObserver) {
        log.info("[gRPC] GenerateChecklist received for employeeId={} department={}",
                request.getEmployeeId(), request.getDepartment());
        try {
            var tasks = checklistService.generate(
                    request.getEmployeeId(),
                    request.getDepartment(),
                    request.getStartDate()
            );
            log.info("[gRPC] Checklist generated: {} tasks for employeeId={}", tasks.size(), request.getEmployeeId());
            responseObserver.onNext(GenerateChecklistResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Checklist generated via gRPC")
                    .setTasksCreated(tasks.size())
                    .build());
        } catch (Exception e) {
            log.error("[gRPC] GenerateChecklist failed for employeeId={}: {}", request.getEmployeeId(), e.getMessage());
            responseObserver.onNext(GenerateChecklistResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Failed: " + e.getMessage())
                    .setTasksCreated(0)
                    .build());
        }
        responseObserver.onCompleted();
    }
}
