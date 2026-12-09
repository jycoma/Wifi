package fr.jycoma.wifiroaming;

import android.Manifest;
import android.content.Context;
import android.location.LocationManager;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.view.WindowManager;

import com.getcapacitor.JSObject;
import com.getcapacitor.PermissionState;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;

/**
 * Lit l'etat de la connexion Wi-Fi courante : BSSID, RSSI, canal, debits.
 * Android exige la permission de localisation pour reveler le SSID et le BSSID.
 */
@CapacitorPlugin(
    name = "WifiInfo",
    permissions = {
        @Permission(alias = "location", strings = { Manifest.permission.ACCESS_FINE_LOCATION })
    }
)
public class WifiInfoPlugin extends Plugin {

    @Override
    public void load() {
        // Garde l'ecran allume pendant la mesure.
        getActivity().runOnUiThread(() ->
            getActivity().getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON));
    }

    @SuppressWarnings("deprecation")
    @PluginMethod
    public void getInfo(PluginCall call) {
        JSObject o = new JSObject();
        boolean granted = getPermissionState("location") == PermissionState.GRANTED;
        o.put("permission", granted);

        boolean locationOn = true;
        LocationManager lm = (LocationManager) getContext().getSystemService(Context.LOCATION_SERVICE);
        if (lm != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            locationOn = lm.isLocationEnabled();
        }
        o.put("locationOn", locationOn);

        WifiManager wm = (WifiManager) getContext().getApplicationContext().getSystemService(Context.WIFI_SERVICE);
        WifiInfo info = wm == null ? null : wm.getConnectionInfo();
        if (info == null) {
            o.put("connected", false);
            call.resolve(o);
            return;
        }

        int rssi = info.getRssi();
        int freq = info.getFrequency();
        boolean connected = rssi > -127 && freq > 0;
        String bssid = info.getBSSID();
        if (bssid == null || bssid.equals("02:00:00:00:00:00")) bssid = "";
        String ssid = info.getSSID();
        if (ssid == null || ssid.equals("<unknown ssid>")) ssid = "";
        if (ssid.length() > 1 && ssid.startsWith("\"") && ssid.endsWith("\"")) {
            ssid = ssid.substring(1, ssid.length() - 1);
        }

        o.put("connected", connected);
        o.put("ssid", ssid);
        o.put("bssid", bssid);
        o.put("rssi", rssi);
        o.put("frequency", freq);
        o.put("linkSpeed", info.getLinkSpeed());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            o.put("rxMbps", info.getRxLinkSpeedMbps());
            o.put("txMbps", info.getTxLinkSpeedMbps());
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            o.put("standard", info.getWifiStandard());
        }
        o.put("state", String.valueOf(info.getSupplicantState()));
        call.resolve(o);
    }
}
