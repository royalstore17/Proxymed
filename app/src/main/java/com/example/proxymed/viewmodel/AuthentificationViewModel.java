package com.example.proxymed.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.proxymed.data.dto.ResetPasswordDto;
import com.example.proxymed.data.dto.SignInDto;
import com.example.proxymed.data.dto.SignUpDto;
import com.example.proxymed.data.entity.Nurse;
import com.example.proxymed.data.repository.NurseRepository;

public class AuthentificationViewModel extends AndroidViewModel {

    private final MutableLiveData<String> message = new MutableLiveData<>();
    private final MutableLiveData<Nurse> signedInNurse = new MutableLiveData<>();

    private final NurseRepository nurseRepository;

    public AuthentificationViewModel(@NonNull Application application) {
        super(application);
        nurseRepository = new NurseRepository(application);
    }

    public LiveData<String> getMessage() {
        return message;
    }

    public LiveData<Nurse> getSignedInNurse() {
        return signedInNurse;
    }
    public void signUp(SignUpDto dto) {
        if (dto == null) {
            message.setValue("Données invalides.");
            return;
        }

        if(!dto.email.contains("@")) {
            message.setValue("Veuillez entrer un courriel valide");
            return;
        }

        if (isEmpty(dto.nom) || isEmpty(dto.prenom) || isEmpty(dto.adresse)
                || isEmpty(dto.email) || isEmpty(dto.telephone) || isEmpty(dto.password)) {
            message.setValue("Veuillez remplir tous les champs.");
            return;
        }

        Nurse nurse = new Nurse();
        nurse.setNom(dto.nom);
        nurse.setPrenom(dto.prenom);
        nurse.setAdresse(dto.adresse);
        nurse.setEmail(dto.email);
        nurse.setTelephone(dto.telephone);
        nurse.setPassword(dto.password);

        nurseRepository.insert(nurse, id -> {
            if (id != null && id > 0) {
                message.setValue("Compte créé avec succès. Vous pouvez vous connecter.");
            } else {
                message.setValue("Erreur : email déjà utilisé ou problème de sauvegarde.");
            }
        });
    }

    public void signIn(SignInDto dto) {
        if (dto == null) {
            message.setValue("Données invalides.");
            return;
        }

        if(!dto.email.contains("@")) {
            message.setValue("Veuillez entrer un courriel valide");
            return;
        }

        nurseRepository.signIn(dto.email, dto.password, nurse -> {
            if (nurse != null) {
                signedInNurse.setValue(nurse);
                message.setValue("Connexion réussie.");
            } else {
                message.setValue("Courriel ou mot de passe incorrect.");
            }
        });
    }
    public void resetPassword(ResetPasswordDto dto) {
        if (dto == null) {
            message.setValue("Données invalides.");
            return;
        }

        if (isEmpty(dto.email) || isEmpty(dto.newPassword) || isEmpty(dto.confirmPassword)) {
            message.setValue("Veuillez remplir tous les champs.");
            return;
        }

        if (!dto.newPassword.equals(dto.confirmPassword)) {
            message.setValue("Les mots de passe ne correspondent pas.");
            return;
        }

        nurseRepository.findByEmail(dto.email, nurse -> {
            if (nurse == null) {
                message.setValue("Aucun compte trouvé avec ce courriel.");
                return;
            }

            nurseRepository.updatePassword(dto.email, dto.newPassword, ok -> {
                if (Boolean.TRUE.equals(ok)) {
                    message.setValue("Mot de passe mis à jour. Vous pouvez vous connecter.");
                } else {
                    message.setValue("Erreur lors de la mise à jour du mot de passe.");
                }
            });
        });
    }

    private boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}