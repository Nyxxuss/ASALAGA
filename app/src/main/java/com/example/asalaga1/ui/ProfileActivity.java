package com.example.asalaga1.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import com.example.asalaga1.R;
import com.example.asalaga1.database.AppRepository;
import com.example.asalaga1.model.User;
import com.example.asalaga1.ui.auth.LoginActivity;
import com.example.asalaga1.util.SessionManager;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvInitial, tvName, tvEmail, tvPhone, tvRole;
    private ImageButton btnBack;
    private Button btnLogout;
    private SwitchMaterial switchDarkMode;
    private View cvAppUpdate;
    private View cvAdminUpdateLink;
    private SessionManager session;
    private AppRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        session = new SessionManager(this);
        repository = new AppRepository(this);

        tvInitial = findViewById(R.id.tv_profile_initial);
        tvName = findViewById(R.id.tv_profile_name);
        tvEmail = findViewById(R.id.tv_profile_email);
        tvPhone = findViewById(R.id.tv_profile_phone);
        tvRole = findViewById(R.id.tv_profile_role);
        btnBack = findViewById(R.id.btn_profile_back);
        btnLogout = findViewById(R.id.btn_logout);
        switchDarkMode = findViewById(R.id.switch_dark_mode);
        cvAppUpdate = findViewById(R.id.cv_app_update);
        cvAdminUpdateLink = findViewById(R.id.cv_admin_update_link);

        // Set visibility of Admin update link configuration based on role
        if ("ADMIN".equals(session.getUserRole())) {
            cvAdminUpdateLink.setVisibility(View.VISIBLE);
        } else {
            cvAdminUpdateLink.setVisibility(View.GONE);
        }

        // Set switch to current saved preference
        switchDarkMode.setChecked(session.isDarkMode());

        // Listen for dark mode toggle
        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            session.setDarkMode(isChecked);
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        btnBack.setOnClickListener(v -> finish());
        btnLogout.setOnClickListener(v -> handleLogout());
        cvAppUpdate.setOnClickListener(v -> checkUpdateAndDownload());
        cvAdminUpdateLink.setOnClickListener(v -> showAdminUpdateLinkDialog());

        loadUserData();
    }

    private void loadUserData() {
        int userId = session.getUserId();
        tvName.setText(session.getUserName());
        tvEmail.setText(session.getUserEmail());
        tvRole.setText(session.getUserRole());

        if (!session.getUserName().isEmpty()) {
            tvInitial.setText(String.valueOf(session.getUserName().charAt(0)).toUpperCase());
        }

        repository.getExecutor().execute(() -> {
            User user = repository.getUserDao().getUserById(userId);
            if (user != null) {
                runOnUiThread(() -> {
                    tvPhone.setText(user.getPhone());
                });
            }
        });
    }

    private void handleLogout() {
        session.logout();
        Toast.makeText(this, "Berhasil keluar akun!", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void checkUpdateAndDownload() {
        android.app.ProgressDialog loadingDialog = android.app.ProgressDialog.show(this, "", "Memeriksa pembaruan...", true);
        repository.getExecutor().execute(() -> {
            try {
                com.google.firebase.firestore.DocumentSnapshot doc = Tasks.await(
                    FirebaseFirestore.getInstance()
                        .collection("app_config")
                        .document("update")
                        .get()
                );
                String apkUrl = null;
                if (doc.exists()) {
                    apkUrl = doc.getString("apkUrl");
                }
                
                if (apkUrl == null || apkUrl.isEmpty()) {
                    // Fallback to direct download template link if not configured in Firestore yet
                    apkUrl = "https://docs.google.com/uc?export=download&id=18VebXn74fQ8b86-7a_2D6x5sA9m7d0o5";
                }
                
                final String finalApkUrl = apkUrl;
                runOnUiThread(() -> {
                    loadingDialog.dismiss();
                    startApkDownload(finalApkUrl);
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    loadingDialog.dismiss();
                    Toast.makeText(ProfileActivity.this, "Gagal memuat link update: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void startApkDownload(String apkUrl) {
        android.app.ProgressDialog progressDialog = new android.app.ProgressDialog(this);
        progressDialog.setTitle("Mengunduh");
        progressDialog.setMessage("Sedang mengunduh versi terbaru...");
        progressDialog.setProgressStyle(android.app.ProgressDialog.STYLE_HORIZONTAL);
        progressDialog.setIndeterminate(false);
        progressDialog.setMax(100);
        progressDialog.setCancelable(false);
        progressDialog.show();

        repository.getExecutor().execute(() -> {
            java.io.InputStream input = null;
            java.io.OutputStream output = null;
            java.net.HttpURLConnection connection = null;
            try {
                java.net.URL url = new java.net.URL(apkUrl);
                connection = (java.net.HttpURLConnection) url.openConnection();
                connection.setConnectTimeout(30000);
                connection.setReadTimeout(30000);
                connection.connect();

                int responseCode = connection.getResponseCode();
                
                // Follow standard redirects (301, 302, 303, 307, 308)
                int redirectsCount = 0;
                while ((responseCode == 301 || responseCode == 302 || responseCode == 303 || responseCode == 307 || responseCode == 308) 
                       && redirectsCount < 5) {
                    String redirectUrl = connection.getHeaderField("Location");
                    connection.disconnect();
                    
                    url = new java.net.URL(redirectUrl);
                    connection = (java.net.HttpURLConnection) url.openConnection();
                    connection.setConnectTimeout(30000);
                    connection.setReadTimeout(30000);
                    connection.connect();
                    responseCode = connection.getResponseCode();
                    redirectsCount++;
                }

                if (responseCode != java.net.HttpURLConnection.HTTP_OK) {
                    throw new Exception("HTTP Server returned: " + responseCode);
                }

                int fileLength = connection.getContentLength();
                input = connection.getInputStream();

                java.io.File apkFile = new java.io.File(getExternalCacheDir(), "Asalaga_Update.apk");
                if (apkFile.exists()) {
                    apkFile.delete();
                }
                output = new java.io.FileOutputStream(apkFile);

                byte[] data = new byte[4096];
                long total = 0;
                int count;
                while ((count = input.read(data)) != -1) {
                    total += count;
                    if (fileLength > 0) {
                        final int progress = (int) (total * 100 / fileLength);
                        runOnUiThread(() -> progressDialog.setProgress(progress));
                    }
                    output.write(data, 0, count);
                }

                output.flush();
                
                runOnUiThread(() -> {
                    progressDialog.dismiss();
                    Toast.makeText(ProfileActivity.this, "Unduhan selesai! Memulai instalasi...", Toast.LENGTH_SHORT).show();
                    installApk(apkFile);
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    progressDialog.dismiss();
                    Toast.makeText(ProfileActivity.this, "Gagal mengunduh: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            } finally {
                try {
                    if (output != null) output.close();
                    if (input != null) input.close();
                } catch (Exception ignored) {}
                if (connection != null) connection.disconnect();
            }
        });
    }

    private void installApk(java.io.File file) {
        if (!file.exists()) return;

        android.net.Uri apkUri = androidx.core.content.FileProvider.getUriForFile(
            this,
            getPackageName() + ".fileprovider",
            file
        );

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(intent);
    }

    private void showAdminUpdateLinkDialog() {
        android.app.ProgressDialog loadingDialog = android.app.ProgressDialog.show(this, "", "Memuat link saat ini...", true);
        
        repository.getExecutor().execute(() -> {
            String currentUrl = "";
            try {
                DocumentSnapshot doc = Tasks.await(
                    FirebaseFirestore.getInstance()
                        .collection("app_config")
                        .document("update")
                        .get()
                );
                if (doc.exists()) {
                    currentUrl = doc.getString("apkUrl");
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            
            final String finalCurrentUrl = currentUrl != null ? currentUrl : "";
            runOnUiThread(() -> {
                loadingDialog.dismiss();
                
                EditText etInput = new EditText(this);
                etInput.setHint("Tempel link direct download APK terbaru...");
                etInput.setText(finalCurrentUrl);
                
                // Add margins to edit text dynamically for aesthetics
                android.widget.FrameLayout container = new android.widget.FrameLayout(this);
                android.widget.FrameLayout.LayoutParams params = new  android.widget.FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 
                    ViewGroup.LayoutParams.WRAP_CONTENT
                );
                params.leftMargin = 50;
                params.rightMargin = 50;
                params.topMargin = 20;
                params.bottomMargin = 20;
                etInput.setLayoutParams(params);
                container.addView(etInput);

                new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Kelola Link Update Aplikasi")
                    .setMessage("Pengguna dapat mengunduh langsung APK terupdate dari link di bawah ini:")
                    .setView(container)
                    .setPositiveButton("Simpan", (dialog, which) -> {
                        String newUrl = etInput.getText().toString().trim();
                        if (newUrl.isEmpty()) {
                            Toast.makeText(this, "Link tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        saveUpdateLinkToFirestore(newUrl);
                    })
                    .setNegativeButton("Batal", null)
                    .show();
            });
        });
    }

    private void saveUpdateLinkToFirestore(String newUrl) {
        android.app.ProgressDialog savingDialog = android.app.ProgressDialog.show(this, "", "Menyimpan...", true);
        repository.getExecutor().execute(() -> {
            try {
                Map<String, Object> data = new HashMap<>();
                data.put("apkUrl", newUrl);
                
                Tasks.await(
                    FirebaseFirestore.getInstance()
                        .collection("app_config")
                        .document("update")
                        .set(data, SetOptions.merge())
                );
                
                runOnUiThread(() -> {
                    savingDialog.dismiss();
                    Toast.makeText(this, "Link update berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    savingDialog.dismiss();
                    Toast.makeText(this, "Gagal menyimpan: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }
}
