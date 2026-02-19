package com.example.projetandroid1;

import static androidx.core.content.ContentProviderCompat.requireContext;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;

import com.example.projetandroid1.data.User;
import com.example.projetandroid1.data.UserViewModel;

public class RegisterFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {


        View view = inflater.inflate(R.layout.fragment_register, container, false);

        Button btRegister = view.findViewById(R.id.btRegister);
        RadioGroup rdGroup = view.findViewById(R.id.radioPoste);

        //champs
        EditText etFirstName = view.findViewById(R.id.etNewFirstName);
        EditText etLastName = view.findViewById(R.id.etNewLastName);
        EditText etNewPassword = view.findViewById(R.id.etNewPassword);
        EditText etNewConfirmPassword = view.findViewById(R.id.etNewConfirmPassword);


        EditText etEmail = view.findViewById(R.id.etEmail);
        EditText etPhoneNumber = view.findViewById(R.id.etPhoneNumber);
        EditText etPracticeNumber = view.findViewById(R.id.etPracticeNumber);
        EditText etSpeciality = view.findViewById(R.id.etSpeciality);


        rdGroup.setOnCheckedChangeListener((radioGroup, checkedId) -> {
            if(checkedId == R.id.radioNurse) {
                etEmail.setVisibility(View.VISIBLE);
                etPhoneNumber.setVisibility(View.VISIBLE);
                etPracticeNumber.setVisibility(View.GONE);
                etSpeciality.setVisibility(View.GONE);
            } else {
                etPracticeNumber.setVisibility(View.VISIBLE);
                etSpeciality.setVisibility(View.VISIBLE);
                etEmail.setVisibility(View.GONE);
                etPhoneNumber.setVisibility(View.GONE);
            }
        });

        UserViewModel viewModel = new ViewModelProvider(this).get(UserViewModel.class);

        btRegister.setOnClickListener(v -> { //au clic on enregistre
            if(etNewPassword.getText().toString().equals(etNewConfirmPassword.getText().toString())) {
                User user = new User();
                user.first_name = etFirstName.getText().toString();
                user.last_name = etLastName.getText().toString();
                user.password = etNewPassword.getText().toString();

                int radioSelected = rdGroup.getCheckedRadioButtonId(); //get le id du radio coché

                if(radioSelected == R.id.radioNurse) {
                    user.role = "nurse";
                    user.email = etEmail.getText().toString();
                    user.phoneNumber = etPhoneNumber.getText().toString();

                } else if (radioSelected == R.id.radioDoctor) {
                    user.role = "doctor";
                    user.practiceNumber = etPracticeNumber.getText().toString();
                    user.speciality = etSpeciality.getText().toString();
                }

                viewModel.insert(user);
                viewModel.getAllUsers();
            }
        });

        // Inflate the layout for this fragment
        return view;
    }
}