package org.project.patientmanagementservice.grpc;

import io.grpc.stub.StreamObserver;
import lombok.AllArgsConstructor;
import org.project.patientmanagementservice.entites.Patient;
import org.project.patientmanagementservice.repositories.PatientRepository;
import org.project.patientmanagementservice.stubs.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.atomic.AtomicInteger;

@Service
@AllArgsConstructor
public class PatientGrpcService extends PatientServiceGrpc.PatientServiceImplBase {

    private PatientRepository patientRepository;

    // ========== UNARY MODEL ==========
    @Override
    public void getPatientById(GetPatientRequest request, StreamObserver<PatientResponse> responseObserver) {
        Patient patient = patientRepository.findById(request.getId()).orElse(null);

        if (patient != null) {
            PatientResponse response = PatientResponse.newBuilder()
                    .setId(patient.getId())
                    .setName(patient.getName())
                    .setEmail(patient.getEmail())
                    .setDescriptionDiagnostic(patient.getDescription_diagnostic())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
        } else {
            responseObserver.onError(new RuntimeException("Patient not found with id: " + request.getId()));
        }
    }

    @Override
    public void createPatient(CreatePatientRequest request, StreamObserver<PatientResponse> responseObserver) {
        Patient patient = Patient.builder()
                .name(request.getName())
                .email(request.getEmail())
                .description_diagnostic(request.getDescriptionDiagnostic())
                .build();

        Patient savedPatient = patientRepository.save(patient);

        PatientResponse response = PatientResponse.newBuilder()
                .setId(savedPatient.getId())
                .setName(savedPatient.getName())
                .setEmail(savedPatient.getEmail())
                .setDescriptionDiagnostic(savedPatient.getDescription_diagnostic())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void getAllPatients(GetAllPatientsRequest request, StreamObserver<GetAllPatientsResponse> responseObserver) {
        List<Patient> patients = patientRepository.findAll();

        GetAllPatientsResponse.Builder responseBuilder = GetAllPatientsResponse.newBuilder();

        for (Patient patient : patients) {
            PatientResponse patientResponse = PatientResponse.newBuilder()
                    .setId(patient.getId())
                    .setName(patient.getName())
                    .setEmail(patient.getEmail())
                    .setDescriptionDiagnostic(patient.getDescription_diagnostic())
                    .build();
            responseBuilder.addPatients(patientResponse);
        }

        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }

    // ========== SERVER STREAMING MODEL ==========
    @Override
    public void getPatientsStream(GetAllPatientsRequest request, StreamObserver<PatientResponse> responseObserver) {
        List<Patient> patients = patientRepository.findAll();

        Timer timer = new Timer();
        AtomicInteger counter = new AtomicInteger(0);

        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                if (counter.get() < patients.size()) {
                    Patient patient = patients.get(counter.getAndIncrement());

                    PatientResponse response = PatientResponse.newBuilder()
                            .setId(patient.getId())
                            .setName(patient.getName())
                            .setEmail(patient.getEmail())
                            .setDescriptionDiagnostic(patient.getDescription_diagnostic())
                            .build();

                    responseObserver.onNext(response);
                } else {
                    responseObserver.onCompleted();
                    timer.cancel();
                }
            }
        }, 0, 1000); // Envoyer un patient toutes les 1 seconde
    }

    // ========== CLIENT STREAMING MODEL ==========
    @Override
    public StreamObserver<CreatePatientRequest> createPatientsStream(StreamObserver<GetAllPatientsResponse> responseObserver) {
        return new StreamObserver<CreatePatientRequest>() {
            List<Patient> patients = new ArrayList<>();

            @Override
            public void onNext(CreatePatientRequest request) {
                // Créer et sauvegarder chaque patient reçu
                Patient patient = Patient.builder()
                        .name(request.getName())
                        .email(request.getEmail())
                        .description_diagnostic(request.getDescriptionDiagnostic())
                        .build();

                Patient savedPatient = patientRepository.save(patient);
                patients.add(savedPatient);
            }

            @Override
            public void onError(Throwable t) {
                System.err.println("Error in createPatientsStream: " + t.getMessage());
            }

            @Override
            public void onCompleted() {
                // Renvoyer tous les patients créés
                GetAllPatientsResponse.Builder responseBuilder = GetAllPatientsResponse.newBuilder();

                for (Patient patient : patients) {
                    PatientResponse patientResponse = PatientResponse.newBuilder()
                            .setId(patient.getId())
                            .setName(patient.getName())
                            .setEmail(patient.getEmail())
                            .setDescriptionDiagnostic(patient.getDescription_diagnostic())
                            .build();
                    responseBuilder.addPatients(patientResponse);
                }

                responseObserver.onNext(responseBuilder.build());
                responseObserver.onCompleted();
            }
        };
    }

    // ========== BI-DIRECTIONAL STREAMING MODEL ==========
    @Override
    public StreamObserver<CreatePatientRequest> patientChat(StreamObserver<PatientResponse> responseObserver) {
        return new StreamObserver<CreatePatientRequest>() {
            @Override
            public void onNext(CreatePatientRequest request) {
                // Créer le patient et renvoyer immédiatement la réponse
                Patient patient = Patient.builder()
                        .name(request.getName())
                        .email(request.getEmail())
                        .description_diagnostic(request.getDescriptionDiagnostic())
                        .build();

                Patient savedPatient = patientRepository.save(patient);

                PatientResponse response = PatientResponse.newBuilder()
                        .setId(savedPatient.getId())
                        .setName(savedPatient.getName())
                        .setEmail(savedPatient.getEmail())
                        .setDescriptionDiagnostic(savedPatient.getDescription_diagnostic())
                        .build();

                responseObserver.onNext(response);
            }

            @Override
            public void onError(Throwable t) {
                System.err.println("Error in patientChat: " + t.getMessage());
            }

            @Override
            public void onCompleted() {
                responseObserver.onCompleted();
            }
        };
    }
}