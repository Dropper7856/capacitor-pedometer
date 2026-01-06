package com.donovanbeulze.capacitor.pedometer;

import android.Manifest;
import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.getcapacitor.annotation.Permission;
import com.getcapacitor.annotation.PermissionCallback;

@CapacitorPlugin(
    name = "capacitorPedometer",
    permissions = {
        @Permission(
            strings = { Manifest.permission.ACTIVITY_RECOGNITION },
            alias = "pedometer"
        )
    }
)
public class capacitorPedometerPlugin extends Plugin {

    private capacitorPedometer implementation;

    @Override
    public void load() {
        implementation = new capacitorPedometer(getContext(), this);
    }

    @PluginMethod
    public void checkPermissions(PluginCall call) {
        JSObject permissionsResult = new JSObject();
        String permission = getPermissionState("pedometer").toString();
        permissionsResult.put("pedometer", permission);
        call.resolve(permissionsResult);
    }

    @PluginMethod
    public void requestPermissions(PluginCall call) {
        requestPermissionForAlias("pedometer", call, "pedometerPermissionsCallback");
    }

    @PermissionCallback
    private void pedometerPermissionsCallback(PluginCall call) {
        JSObject permissionsResult = new JSObject();
        String permission = getPermissionState("pedometer").toString();
        permissionsResult.put("pedometer", permission);
        call.resolve(permissionsResult);
    }

    @PluginMethod
    public void isAvailable(PluginCall call) {
        JSObject ret = new JSObject();
        ret.put("available", implementation.isAvailable());
        call.resolve(ret);
    }

    @PluginMethod(returnType = PluginMethod.RETURN_CALLBACK)
    public void addListener(PluginCall call) {
        super.addListener(call);
        // Start listening when first listener is added
        if (implementation != null) {
            implementation.startListening();
        }
    }

    @PluginMethod
    public void removeAllListeners(PluginCall call) {
        super.removeAllListeners(call);
        // Stop listening when all listeners are removed
        if (implementation != null) {
            implementation.stopListening();
        }
    }

    public void notifyMeasurement(JSObject data) {
        notifyListeners("measurement", data);
    }

    @Override
    protected void handleOnPause() {
        if (implementation != null) {
            implementation.stopListening();
        }
        super.handleOnPause();
    }

    @Override
    protected void handleOnResume() {
        if (implementation != null && hasListeners("measurement")) {
            implementation.startListening();
        }
        super.handleOnResume();
    }

    @Override
    protected void handleOnDestroy() {
        if (implementation != null) {
            implementation.stopListening();
        }
        super.handleOnDestroy();
    }
}
