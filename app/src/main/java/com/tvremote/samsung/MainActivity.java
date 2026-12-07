package com.tvremote.samsung;

import android.Manifest;
import android.content.Intent;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.tvremote.samsung.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private SamsungTvRemote remote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        remote = new SamsungTvRemote(this);
        binding.tvStatus.setText("Scanning for Samsung TVs...");

        binding.refreshButton.setOnClickListener(v -> remote.discoverTv(binding.tvList));
        binding.smartViewButton.setOnClickListener(v -> openCastingPanel());
        binding.pairButton.setOnClickListener(v -> remote.pair());

        setupRemoteButtons();
        remote.discoverTv(binding.tvList);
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
            .setMessage("On your Samsung TV, accept the Smart View or screen-sharing prompt. Android's casting panel will open.")
            .setPositiveButton("Open Cast", (dialog, which) -> {
                startActivity(new Intent(Settings.ACTION_CAST_SETTINGS));
            })
            .setNegativeButton("Cancel", null)
            .show();
    }

    @Override
    protected void onDestroy() {
        if (remote != null) remote.close();
        super.onDestroy();
    }
}
