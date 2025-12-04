package org.project.patientmanagementservice.web;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;
import lombok.AllArgsConstructor;
import org.project.patientmanagementservice.dtos.PatientDto;
import org.project.patientmanagementservice.entites.Patient;
import org.project.patientmanagementservice.mapper.PatientMapper;
import org.project.patientmanagementservice.repositories.PatientRepository;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
@WebService
public class PatientSoapService {
    public PatientRepository patientRepository;
    public PatientMapper patientMapper;

    public List<Patient> patientList(){
        return patientRepository.findAll();
    }
    @WebMethod
    public Patient patientById(@WebParam(name = "id") Long id){
        return patientRepository.findById(id).orElse(null);
    }
    @WebMethod
    public Patient savePatient(@WebParam(name = "patient") PatientDto patientDTO){
        Patient patient= patientMapper.fromPatientDTOtoPatient(patientDTO);
        return patientRepository.save(patient);
    }

}
