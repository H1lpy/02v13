package ru.demo.sessia13.model;

import jakarta.persistence.*;

import java.io.Serializable;

@Entity
@Table(name = "patients")
public class Patient implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private int numberpp;

    @Column(name = "patient_code", length = 20)
    private String patientCode;

    @Column(name = "insurance_number", length = 20)
    private String insuranceNumber;

    @Column(name = "organization", length = 100)
    private String organization;

    public Patient() {}

    public Patient(String patientCode, String insuranceNumber, String organization) {
        this.patientCode = patientCode;
        this.insuranceNumber = insuranceNumber;
        this.organization = organization;
    }

    public String getId() { return String.valueOf(numberpp); }
    public void setId(int id) { this.numberpp = id; }

    public String getPatientCode() { return patientCode; }
    public void setPatientCode(String patientCode) { this.patientCode = patientCode; }

    public String getInsuranceNumber() { return insuranceNumber; }
    public void setInsuranceNumber(String insuranceNumber) { this.insuranceNumber = insuranceNumber; }

    public String getOrganization() { return organization; }
    public void setOrganization(String organization) { this.organization = organization; }
}