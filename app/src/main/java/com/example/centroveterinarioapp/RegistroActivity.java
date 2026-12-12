package com.example.centroveterinarioapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegistroActivity extends AppCompatActivity {

    public static final String COLECCION_USUARIOS = "usuarios";

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private EditText inputNombre;
    private EditText inputEmail;
    private EditText inputPassword;
    private ProgressBar progreso;
    private Button botonRegistrarme;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        inputNombre = findViewById(R.id.input_nombre_registro);
        inputEmail = findViewById(R.id.input_email_registro);
        inputPassword = findViewById(R.id.input_password_registro);
        botonRegistrarme = findViewById(R.id.boton_registrarme);
        progreso = findViewById(R.id.progreso_registro);
        Button botonIrLogin = findViewById(R.id.boton_ir_login);

        botonRegistrarme.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (validarEntrada()) {
                    registrarUsuario();
                }
            }
        });

        botonIrLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RegistroActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private boolean validarEntrada() {
        String nombre = inputNombre.getText().toString().trim();
        String email = inputEmail.getText().toString().trim();
        String password = inputPassword.getText().toString().trim();

        if (nombre.isEmpty()) {
            inputNombre.setError(getString(R.string.error_nombre_vacio));
            return false;
        }
        if (email.isEmpty()) {
            inputEmail.setError(getString(R.string.error_email_vacio));
            return false;
        }
        if (password.length() < 6) {
            inputPassword.setError(getString(R.string.error_password_corta));
            return false;
        }
        return true;
    }

    private void registrarUsuario() {
        mostrarCargando(true);
        String email = inputEmail.getText().toString().trim();
        String password = inputPassword.getText().toString().trim();

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            FirebaseUser usuario = mAuth.getCurrentUser();
                            if (usuario != null) {
                                guardarUsuario(usuario);
                            }
                        } else {
                            mostrarCargando(false);
                            mostrarMensaje(getString(R.string.toast_registro_error));
                        }
                    }
                });
    }

    private void guardarUsuario(FirebaseUser usuario) {
        String nombre = inputNombre.getText().toString().trim();

        Map<String, Object> datos = new HashMap<>();
        datos.put("nombre", nombre);
        datos.put("email", usuario.getEmail());

        db.collection(COLECCION_USUARIOS)
                .document(usuario.getUid())
                .set(datos)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        mostrarCargando(false);
                        mostrarMensaje(getString(R.string.toast_registro_ok));
                        irAlInicio();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        mostrarCargando(false);
                        mostrarMensaje(getString(R.string.toast_registro_error));
                    }
                });
    }

    private void irAlInicio() {
        Intent intent = new Intent(RegistroActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void mostrarCargando(boolean cargando) {
        if (cargando) {
            progreso.setVisibility(View.VISIBLE);
        } else {
            progreso.setVisibility(View.GONE);
        }
        botonRegistrarme.setEnabled(!cargando);
    }

    private void mostrarMensaje(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }
}
