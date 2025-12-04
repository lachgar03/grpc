package org.project.patientmanagementservice.grpc;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import lombok.AllArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@AllArgsConstructor
public class GrpcServer implements CommandLineRunner {

    private PatientGrpcService patientGrpcService;

    @Override
    public void run(String... args) throws Exception {
        Server server = ServerBuilder.forPort(9090)
                .addService(patientGrpcService)
                .build();

        server.start();
        System.out.println("gRPC Server started on port 9090");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down gRPC server");
            server.shutdown();
            System.out.println("gRPC server shut down successfully");
        }));

        server.awaitTermination();
    }
}