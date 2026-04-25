package com.example.proxymed.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.example.proxymed.api.ApiClient;
import com.example.proxymed.data.db.AppDatabase;
import com.example.proxymed.data.dto.SignInDto;
import com.example.proxymed.data.dto.SignUpDto;
import com.example.proxymed.data.entity.Nurse;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthentificationViewModel extends AndroidViewModel {

    public MutableLiveData<Nurse> nurseLiveData = new MutableLiveData<>();
    public MutableLiveData<String> errorLiveData = new MutableLiveData<>();
    public MutableLiveData<Boolean> successLiveData = new MutableLiveData<>();

    public AuthentificationViewModel(@NonNull Application application) {
        super(application);
    }

    // Inscription infirmier
    public void signup(SignUpDto dto) {
        ApiClient.getService().signup(dto).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> nurseMap = (Map<String, Object>) response.body().get("nurse");
                    if (nurseMap != null) {
                        Nurse nurse = new Nurse();
                        nurse.setId(((Double) nurseMap.get("id")).intValue());
                        nurse.setNom((String) nurseMap.get("nom"));
                        nurse.setPrenom((String) nurseMap.get("prenom"));
                        nurse.setEmail((String) nurseMap.get("email"));
                        nurse.setTelephone(nurseMap.get("telephone") != null ? (String) nurseMap.get("telephone") : "");
                        nurse.setAdresse(nurseMap.get("adresse") != null ? (String) nurseMap.get("adresse") : "");
                        // Sauvegarder dans Room
                        new Thread(() -> {
                            AppDatabase db = AppDatabase.getInstance(getApplication());
                            db.nurseDao().insert(nurse);
                        }).start();
                        nurseLiveData.postValue(nurse);
                    }
                } else {
                    errorLiveData.postValue("Erreur : " + response.code());
                }
            }
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                errorLiveData.postValue("Erreur réseau : " + t.getMessage());
            }
        });
    }

    //Connexion infirmier
    public void signin(String email, String password) {
        SignInDto dto = new SignInDto(email, password);
        ApiClient.getService().signin(dto).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> nurseMap = (Map<String, Object>) response.body().get("nurse");
                    if (nurseMap != null) {
                        Nurse nurse = new Nurse();
                        nurse.setId(((Double) nurseMap.get("id")).intValue());
                        nurse.setNom((String) nurseMap.get("nom"));
                        nurse.setPrenom((String) nurseMap.get("prenom"));
                        nurse.setEmail((String) nurseMap.get("email"));
                        nurse.setTelephone(nurseMap.get("telephone") != null ? (String) nurseMap.get("telephone") : "");
                        nurse.setAdresse(nurseMap.get("adresse") != null ? (String) nurseMap.get("adresse") : "");
                        // Sauvegarder dans Room localement
                        new Thread(() -> {
                            AppDatabase db = AppDatabase.getInstance(getApplication());
                            db.nurseDao().insert(nurse);
                        }).start();
                        nurseLiveData.postValue(nurse);
                    }
                    successLiveData.postValue(true);
                } else {
                    errorLiveData.postValue("Email ou mot de passe incorrect");
                }
            }
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                errorLiveData.postValue("Erreur réseau : " + t.getMessage());
            }
        });
    }

    //Connexion médecin
    public void signinDoctor(String numeroPraticien) {
        Map<String, String> body = new HashMap<>();
        body.put("numeroPraticien", numeroPraticien);
        ApiClient.getService().signinDoctor(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful()) {
                    successLiveData.postValue(true);
                } else {
                    errorLiveData.postValue("Numéro de praticien introuvable");
                }
            }
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                errorLiveData.postValue("Erreur réseau : " + t.getMessage());
            }
        });
    }

    // Reset mot de passe
    public void resetPassword(String email, String newPassword) {
        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("newPassword", newPassword);
        ApiClient.getService().resetPassword(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful()) {
                    successLiveData.postValue(true);
                } else {
                    errorLiveData.postValue("Email introuvable");
                }
            }
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                errorLiveData.postValue("Erreur réseau : " + t.getMessage());
            }
        });
    }
}