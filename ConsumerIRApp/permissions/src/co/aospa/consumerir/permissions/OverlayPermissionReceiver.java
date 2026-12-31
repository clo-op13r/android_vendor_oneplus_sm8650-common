/*
 * SPDX-FileCopyrightText: Paranoid Android
 * SPDX-License-Identifier: Apache-2.0
 */
package co.aospa.consumerir.permissions;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Process;

import java.util.Arrays;

public final class OverlayPermissionReceiver extends BroadcastReceiver {
    private static final String IR_REMOTE_PACKAGE = "com.oplus.consumerIRApp";

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!Intent.ACTION_LOCKED_BOOT_COMPLETED.equals(intent.getAction())
                && !Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            return;
        }

        final PackageManager packageManager = context.getPackageManager();
        final PackageInfo remote;
        try {
            remote = packageManager.getPackageInfo(IR_REMOTE_PACKAGE,
                    PackageManager.GET_PERMISSIONS | PackageManager.MATCH_DIRECT_BOOT_AWARE
                            | PackageManager.MATCH_DIRECT_BOOT_UNAWARE);
        } catch (PackageManager.NameNotFoundException e) {
            return;
        }

        final ApplicationInfo app = remote.applicationInfo;
        if (app == null || (app.flags & ApplicationInfo.FLAG_SYSTEM) == 0 || !app.isProduct()
                || remote.requestedPermissions == null
                || !Arrays.asList(remote.requestedPermissions)
                        .contains(Manifest.permission.SYSTEM_ALERT_WINDOW)) {
            return;
        }

        // Stock authorizes Rename through an Oplus window permission. Android checks
        // SYSTEM_ALERT_WINDOW when the overlay AppOp is at its default. It has the
        // development protection flag, so it can be granted as a package permission.
        if (packageManager.checkPermission(Manifest.permission.SYSTEM_ALERT_WINDOW,
                IR_REMOTE_PACKAGE) != PackageManager.PERMISSION_GRANTED) {
            packageManager.grantRuntimePermission(IR_REMOTE_PACKAGE,
                    Manifest.permission.SYSTEM_ALERT_WINDOW, Process.myUserHandle());
        }
    }
}
