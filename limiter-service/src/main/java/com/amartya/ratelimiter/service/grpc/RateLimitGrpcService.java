package com.amartya.ratelimiter.service.grpc;

import com.amartya.ratelimiter.grpc.v1.CheckRequest;
import com.amartya.ratelimiter.grpc.v1.CheckResponse;
import com.amartya.ratelimiter.grpc.v1.RateLimitServiceGrpc;
import com.amartya.ratelimiter.service.policy.PolicyRegistry;
import com.amartya.ratelimiter.service.resilience.ResilientRateLimiter;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

/**
 * DAY 9: the same check as CheckController, over gRPC on port 9090.
 *
 * The classes CheckRequest / CheckResponse / RateLimitServiceGrpc are GENERATED from
 * src/main/proto/ratelimit.proto when you run `mvn compile`. (Different Java package from the REST DTOs.)
 *
 * gRPC server style: you don't "return" a response. You push it into a StreamObserver:
 *   responseObserver.onNext(response);   // send
 *   responseObserver.onCompleted();      // done
 * On errors: responseObserver.onError(Status.INVALID_ARGUMENT.withDescription("...").asRuntimeException())
 *
 * Test by hand with grpcurl (brew install grpcurl):
 *   grpcurl -plaintext -d '{"tenant_id":"acme","resource":"orders","cost":1}' localhost:9090 ratelimit.v1.RateLimitService/Check
 * (grpcurl needs server reflection: add the grpc-services dependency + enable reflection, or pass -proto.)
 */
@GrpcService
public class RateLimitGrpcService extends RateLimitServiceGrpc.RateLimitServiceImplBase {

    private final PolicyRegistry policies;
    private final ResilientRateLimiter limiter;

    public RateLimitGrpcService(PolicyRegistry policies, ResilientRateLimiter limiter) {
        this.policies = policies;
        this.limiter = limiter;
    }

    @Override
    public void check(CheckRequest request, StreamObserver<CheckResponse> responseObserver) {
        // TODO:
        //  1. validate: tenant_id and resource not blank, cost >= 1 (default cost 0 -> treat as 1)
        //  2. Decision d = limiter.tryAcquire(policies.find(request.getTenantId(), request.getResource()), cost);
        //  3. CheckResponse.newBuilder().setAllowed(...).setRemaining(...).setRetryAfterMs(...).build()
        //  4. onNext + onCompleted
        responseObserver.onError(io.grpc.Status.UNIMPLEMENTED.withDescription("TODO: RateLimitGrpcService.check").asRuntimeException());
    }
}
