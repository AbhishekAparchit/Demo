package com.example.braindump;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Firebase;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;


public class Signup extends AppCompatActivity {

    private TextInputEditText signupEmail, sPassword;

    private RelativeLayout mSignup;
    private TextView goToLogin;

    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
       // getSupportActionBar().hide();

        signupEmail = findViewById(R.id.signupEmail);
        sPassword = findViewById(R.id.signupPassword);
        mSignup = findViewById(R.id.signup);
        goToLogin = findViewById(R.id.goToLogin);

        firebaseAuth = FirebaseAuth.getInstance();


        goToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(Signup.this, MainActivity.class));
                finish();
            }
        });

        mSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String mail = signupEmail.getText().toString().trim();
                String password = sPassword.getText().toString().trim();
                if(mail.isEmpty() || password.isEmpty()){
                    Toast.makeText(Signup.this, "All Fields Required ", Toast.LENGTH_SHORT).show();
                } else if (password.length()<6) {
                    Toast.makeText(Signup.this, "Password Should Greater Than 7 digits", Toast.LENGTH_SHORT).show();

                }else {
                    //register the user whit firebase

                    firebaseAuth.createUserWithEmailAndPassword(mail,password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {

                            if (task.isSuccessful()){
                                Toast.makeText(Signup.this, "Registration Successful", Toast.LENGTH_SHORT).show();
                                sendEmailVerification();
                            }else {
                                Toast.makeText(Signup.this, task.getException().getMessage(), Toast.LENGTH_LONG).show();

                            }

                        }
                    });
                }
            }
        });


    }
            //send email verification
    private void sendEmailVerification(){
        FirebaseUser firebaseUser =firebaseAuth.getCurrentUser();
        if (firebaseUser!=null){
            firebaseUser.sendEmailVerification().addOnCompleteListener(new OnCompleteListener<Void>() {
                @Override
                public void onComplete(@NonNull Task<Void> task) {
                    Toast.makeText(Signup.this, "Verification Email is Send ,Verify and Log In Again ", Toast.LENGTH_SHORT).show();
                    firebaseAuth.signOut();
                    finish();
                    startActivity(new Intent(Signup.this,MainActivity.class));
                }
            });
        }else {
            Toast.makeText(this, "Failed To Send Verification Email ", Toast.LENGTH_SHORT).show();
        }
    }
}