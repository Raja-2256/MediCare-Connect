package com.example.medicareconnect;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.widget.Toast;

public class SystemStatusReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        if (intent.getAction() == null) return;

        switch (intent.getAction()) {

            // 🔹 INTERNET CONNECTIVITY CHANGE
            case ConnectivityManager.CONNECTIVITY_ACTION:

                if (isNetworkAvailable(context)) {

                    // ✅ Internet is back
                    Toast.makeText(context,
                            "Internet Connected",
                            Toast.LENGTH_SHORT).show();

                } else {

                    // ❌ No Internet
                    Toast.makeText(context,
                            "No Internet Connection! Cannot book appointments",
                            Toast.LENGTH_LONG).show();

                    Intent offlineIntent =
                            new Intent(context, NoInternetActivity.class);
                    offlineIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(offlineIntent);
                }
                break;

            // 🔹 BATTERY LOW
            case Intent.ACTION_BATTERY_LOW:

                Toast.makeText(context,
                        "Battery Low! Please charge your phone",
                        Toast.LENGTH_LONG).show();
                break;
        }
    }

    /**
     * ✅ Modern network check
     */
    private boolean isNetworkAvailable(Context context) {

        ConnectivityManager cm =
                (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);

        if (cm == null) return false;

        Network network = cm.getActiveNetwork();
        if (network == null) return false;

        NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
        if (capabilities == null) return false;

        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }
}
