package com.tvremote.samsung;

import android.content.Intent;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.tvremote.samsung.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private SamsungTvRemote remote;
    private String tvIp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        remote = new SamsungTvRemote(this);
        tvIp = getPreferences(MODE_PRIVATE).getString("tv_ip", "");
        binding.tvStatus.setText("Samsung TV Remote");

        binding.refreshButton.setOnClickListener(v -> remote.discoverTv(binding.tvList));
        binding.pairButton.setOnClickListener(v -> askForTvIp());
        binding.smartViewButton.setOnClickListener(v -> openCastingPanel());
        binding.tvList.setOnItemClickListener((parent, view, position, id) -> askForTvIp());

        setupRemoteButtons();
        remote.discoverTv(binding.tvList);
        if (!tvIp.isEmpty()) binding.tvStatus.setText("Saved TV: " + tvIp);
    }

    private void askForTvIp() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_PHONE);
        input.setHint("192.168.1.20");
        input.setText(tvIp);

        new AlertDialog.Builder(this)
            .setTitle("Connect to Samsung TV")
            .setMessage("Enter the TV IP address. Phone and TV must use the same Wi-Fi.")
            .setView(input)
            .setPositiveButton("Pair", (dialog, which) -> {
                tvIp = input.getText().toString().trim();
                if (tvIp.isEmpty()) {
                    Toast.makeText(this, "TV IP address is required", Toast.LENGTH_SHORT).show();
                    return;
                }
                getPreferences(MODE_PRIVATE).edit().putString("tv_ip", tvIp).apply();
                binding.tvStatus.setText("Pairing with " + tvIp + "...");
                remote.pair(tvIp);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void setupRemoteButtons() {
        binding.powerButton.setOnClickListener(v -> remote.command("KEY_POWER"));
        binding.volumeUp.setOnClickListener(v -> remote.command("KEY_VOLUP"));
        binding.volumeDown.setOnClickListener(v -> remote.command("KEY_VOLDOWN"));
        binding.mute.setOnClickListener(v -> remote.command("KEY_MUTE"));
        binding.channelUp.setOnClickListener(v -> remote.command("KEY_CHUP"));
        binding.channelDown.setOnClickListener(v -> remote.command("KEY_CHDOWN"));
        binding.home.setOnClickListener(v -> remote.command("KEY_HOME"));
        binding.back.setOnClickListener(v -> remote.command("KEY_RETURN"));
        binding.up.setOnClickListener(v -> remote.command("KEY_UP"));
        binding.down.setOnClickListener(v -> remote.command("KEY_DOWN"));
        binding.left.setOnClickListener(v -> remote.command("KEY_LEFT"));
        binding.right.setOnClickListener(v -> remote.command("KEY_RIGHT"));
        binding.enter.setOnClickListener(v -> remote.command("KEY_ENTER"));
        binding.menu.setOnClickListener(v -> remote.command("KEY_MENU"));
    }

    private void openCastingPanel() {
        WifiManager wifi = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
        if (wifi != null && !wifi.isWifiEnabled()) {
            Toast.makeText(this, "Connect to the same Wi-Fi network as the TV", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY));
            return;
        }

        new AlertDialog.Builder(this)
            .setTitle("Samsung screen sharing")
            .setMessage("Accept the screen-sharing prompt on the TV, then open Android's Cast settings.")
            .setPositiveButton("Open Cast", (dialog, which) ->
                startActivity(new Intent(Settings.ACTION_CAST_SETTINGS)))
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    protected void onDestroy() {
        if (remote != null) remote.close();
        super.onDestroy();
    }
}
