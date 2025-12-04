package org.project.patientmanagementservice.mapper;

import org.modelmapper.ModelMapper;
import org.project.patientmanagementservice.entites.Patient;
import org.springframework.stereotype.Component;

@Component
public class PatientMapper {
    private ModelMapper modelMapper= new ModelMapper();
    public Patient fromPatientDTOtoPatient(Object patientDTO){
        Patient patient= modelMapper.map(patientDTO, Patient.class);
        return patient;
    }
}
