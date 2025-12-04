package org.project.patientmanagementservice;

import org.project.patientmanagementservice.repositories.PatientRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.project.patientmanagementservice.entites.Patient;
@SpringBootApplication
public class PatientManagementServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PatientManagementServiceApplication.class, args);
    }
    @Bean
    CommandLineRunner start(PatientRepository patientRepository) {
        return args -> {
            patientRepository.save(Patient.builder().name("zineb").email("zineb@gmail.om").description_diagnostic("Check-up").build());
            patientRepository.save(Patient.builder().name("ayoub").email("ayoub@gmail.om").description_diagnostic("scanner").build());
            patientRepository.save(Patient.builder().name("hamza").email("hamza@gmail.om").description_diagnostic("medical analaysis").build());
            patientRepository.save(Patient.builder().name("said").email("said@gmail.om").description_diagnostic("Check-up").build());
        };
    }
}
