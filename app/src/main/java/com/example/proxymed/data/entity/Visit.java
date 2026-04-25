package com.example.proxymed.data.entity;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "Visit")
public class Visit {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private int nurseId;

    // Infos générales
    private String patientName;
    private String date;

    // Photo attachée
    private String photoUri;

    // Constantes vitales
    private Integer pression;     // Pression artérielle
    private Float glycemia;       // Glycémie
    private Float weight;         // Poids
    private Integer respRate;     // Fréquence respiratoire
    private Integer heartRate;    // Fréquence cardiaque
    private Integer spo2;         // SpO2

    // Observations
    private String generalState;  // État général
    private String extraNotes;    // Notes supplémentaires

    // Géolocalisation
    private Double latitude;
    private Double longitude;

    private String address;

    private String doctorNote;   // note du médecin
    private boolean archived;    // archivée ou non

    public Visit() {}

    public Visit(String patientName, String date) {
        this.patientName = patientName;
        this.date = date;
    }
    public String getDoctorNote() { return doctorNote; }
    public void setDoctorNote(String doctorNote) { this.doctorNote = doctorNote; }

    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getPhotoUri() { return photoUri; }
    public void setPhotoUri(String photoUri) { this.photoUri = photoUri; }

    public Integer getPression() { return pression; }
    public void setPression(Integer pression) { this.pression = pression; }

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

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getNurseId() { return nurseId; }
    public void setNurseId(int nurseId) { this.nurseId = nurseId; }
}
