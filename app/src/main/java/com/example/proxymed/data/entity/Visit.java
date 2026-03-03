package com.example.proxymed.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Visit")
public class Visit {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String patientName;
    private String date;


    private Integer systolic;     // Pression artérielle systolique
    private Integer diastolic;    // Pression artérielle diastolique
    private Float glycemia;       // Glycémie
    private Float weight;         // Poids
    private Integer respRate;     // Fréquence respiratoire
    private Integer heartRate;    // Fréquence cardiaque
    private Integer spo2;

    // Observations
    private String generalState;  // État général
    private String extraNotes;    // Notes supplémentaires


    public Visit() {}

    public Visit(String patientName, String date) {
        this.patientName = patientName;
        this.date = date;
    }

    // Getters & Setters

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public Integer getSystolic() { return systolic; }
    public void setSystolic(Integer systolic) { this.systolic = systolic; }

    public Integer getDiastolic() { return diastolic; }
    public void setDiastolic(Integer diastolic) { this.diastolic = diastolic; }

    public Float getGlycemia() { return glycemia; }
    public void setGlycemia(Float glycemia) { this.glycemia = glycemia; }

    public Float getWeight() { return weight; }
    public void setWeight(Float weight) { this.weight = weight; }

    public Integer getRespRate() { return respRate; }
    public void setRespRate(Integer respRate) { this.respRate = respRate; }

    public Integer getHeartRate() { return heartRate; }
    public void setHeartRate(Integer heartRate) { this.heartRate = heartRate; }

    public Integer getSpo2() { return spo2; }
    public void setSpo2(Integer spo2) { this.spo2 = spo2; }

    public String getGeneralState() { return generalState; }
    public void setGeneralState(String generalState) { this.generalState = generalState; }

    public String getExtraNotes() { return extraNotes; }
    public void setExtraNotes(String extraNotes) { this.extraNotes = extraNotes; }
}