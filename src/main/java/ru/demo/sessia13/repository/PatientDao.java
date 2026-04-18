package ru.demo.sessia13.repository;

import ru.demo.sessia13.model.Patient;

public class PatientDao extends BaseDao<Patient> {
    public PatientDao() { super(Patient.class); }
}