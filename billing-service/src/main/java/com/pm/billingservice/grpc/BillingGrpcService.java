package com.pm.billingservice.grpc;

import billing.BillingRequest;
import billing.BillingResponse;
import billing.BillingServiceGrpc.BillingServiceImplBase;
import com.pm.billingservice.dto.BillingAccountResponseDTO;
import com.pm.billingservice.service.BillingService;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@GrpcService
public class BillingGrpcService extends BillingServiceImplBase {
    private static final Logger log = LoggerFactory.getLogger(BillingGrpcService.class);
    private final BillingService billingService;

    public BillingGrpcService(BillingService billingService) {
        this.billingService = billingService;
    }

    @Override
    public void createBillingAccount(BillingRequest billingRequest,
                                     StreamObserver<BillingResponse> responseObserver) {
        log.info("CreateBillingAccount gRPC request received [patientId={}, name={}, email={}]",
                billingRequest.getPatientId(), billingRequest.getName(),
                billingRequest.getEmail());

        BillingAccountResponseDTO account = billingService.createBillingAccount(
                billingRequest.getPatientId(),
                billingRequest.getName(),
                billingRequest.getEmail());

        BillingResponse response = BillingResponse.newBuilder()
                .setAccountId(account.getId())
                .setStatus(account.getStatus())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}
