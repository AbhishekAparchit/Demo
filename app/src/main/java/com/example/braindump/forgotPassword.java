package com.example.braindump;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;

import java.time.Instant;

public class forgotPassword extends AppCompatActivity {
    private EditText forgetPassword;
    private Button passwordrecoverButton;
    private TextView goBackToLogin;

    FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgotpassword);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        forgetPassword = findViewById(R.id.forgetPasswordT);
        passwordrecoverButton = findViewById(R.id.passwordRecoverButton);
        goBackToLogin = findViewById(R.id.goBackToLogin);
        firebaseAuth=FirebaseAuth.getInstance();

        forgetPassword.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(forgotPassword.this,MainActivity.class);
                startActivity(intent);
            }
        });
        goBackToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(forgotPassword.this,MainActivity.class);
                startActivity(intent);
            }
        });


        passwordrecoverButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String mail = passwordrecoverButton.getText().toString().trim();
                if (mail.isEmpty()){
                    Toast.makeText(forgotPassword.this, "Enter Your Mail First ", Toast.LENGTH_SHORT).show();
                }
                else {
                    //we have

                    firebaseAuth.sendPasswordResetEmail(mail).addOnCompleteListener(new OnCompleteListener<Void>() {
                        @Override
                        public void onComplete(@NonNull Task<Void> task) {
                            if (task.isSuccessful()){
                                Toast.makeText(forgotPassword.this, "Mail send , You cane recover your password using Mail", Toast.LENGTH_SHORT).show();
                                finish();
                                startActivity(new Intent(forgotPassword.this,MainActivity.class));
                            }
                            else {
                                Toast.makeText(forgotPassword.this, "Email is Wrong or Account is Not Exist", Toast.LENGTH_SHORT).show();
                            }


                        }
                    });
                }
            }
        });

    }
}