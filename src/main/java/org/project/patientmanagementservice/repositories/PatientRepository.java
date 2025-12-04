package org.project.patientmanagementservice.repositories;

import org.project.patientmanagementservice.entites.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, Long> {
}
