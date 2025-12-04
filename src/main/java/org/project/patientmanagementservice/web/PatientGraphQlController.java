package org.project.patientmanagementservice.web;

import lombok.AllArgsConstructor;
import org.project.patientmanagementservice.dtos.PatientDto;
import org.project.patientmanagementservice.entites.Patient;
import org.project.patientmanagementservice.mapper.PatientMapper;
import org.project.patientmanagementservice.repositories.PatientRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@AllArgsConstructor
public class PatientGraphQlController {
    private final PatientRepository patientRepository;
    private final PatientMapper patientMapper;

    @QueryMapping
    public List<Patient> allPatients(){
        return patientRepository.findAll();
    }
    @QueryMapping
    public Patient patientById(@Argument Long id){
        Patient patient= patientRepository.findById(id).orElse(null);
        if (patient==null) throw new RuntimeException(String.format("Patient with id %s not found", id));
        return patient;
    }
    @MutationMapping
    public Patient savePatient(@Argument PatientDto patient){
        Patient c=patientMapper.fromPatientDTOtoPatient(patient);
        return patientRepository.save(c);
    }
}
