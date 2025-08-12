package io.sahil.callmonitorpoc;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import io.sahil.callmonitorpoc.db.NotificationDatabase;
import io.sahil.callmonitorpoc.db.NotificationEntity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Button start = findViewById(R.id.start);
        Button stop = findViewById(R.id.stop);
        Button export = findViewById(R.id.export);
        Button permission = findViewById(R.id.permission);

        permission.setOnClickListener(v -> {
            Intent permissionIntent = new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS);
            startActivity(permissionIntent);
        });

        start.setOnClickListener(v -> {
            startService(new Intent(this, ForegroundService.class));
        });

        stop.setOnClickListener(v -> {
            stopService(new Intent(this, ForegroundService.class));
        });

        export.setOnClickListener(v -> {
            export();
        });
    }

    public void export() {
        Executor executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {

                JSONArray array = new JSONArray();

                NotificationDatabase db = NotificationDatabase.getInstance(getApplicationContext());
                List<NotificationEntity> list = db.notificationDao().getAllNotifications();

                for(NotificationEntity entity: list){
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("title", entity.title);
                    jsonObject.put("text", entity.text);
                    jsonObject.put("package_name", entity.packageName);
                    jsonObject.put("timestamp", entity.timestamp);
                    array.put(jsonObject);
                }

                writeToFile(array);
            } catch (Exception e){
                e.printStackTrace();
                runOnUiThread(() -> {
                    Toast.makeText(getApplicationContext(), "Something went wrong!", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void writeToFile(JSONArray array){
        String filename = "app_usage.json";
        try {
            File file = new File(getCacheDir(), filename);
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(array.toString(4).getBytes(StandardCharsets.UTF_8));
            fos.flush();

            Uri uri = FileProvider.getUriForFile(getApplicationContext(),
                    getPackageName() + ".fileprovider",
                    file);

            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("application/json");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, "Share JSON file"));
        } catch (Exception e){
            e.printStackTrace();
            Toast.makeText(getApplicationContext(), "Something went wrong!", Toast.LENGTH_SHORT).show();
        }

    }


}