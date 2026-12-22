package id.akademigaruda.app.utils;

import android.content.Context;
import android.content.res.ColorStateList;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import id.akademigaruda.app.R;

/**
 * Menghasilkan inisial 2 huruf dan warna container avatar sesuai desain Material 3 HTML.
 */
public final class InitialsHelper {

    private InitialsHelper() {
    }

    public static String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "GM";
        }
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[1].substring(0, 1)).toUpperCase();
    }

    public static void applyAvatarStyle(TextView tvAvatar, String name, int position) {
        Context ctx = tvAvatar.getContext();
        tvAvatar.setText(getInitials(name));

        int bgRes;
        int fgRes;
        switch (Math.abs(position) % 3) {
            case 1:
                bgRes = R.color.secondary_container;
                fgRes = R.color.on_secondary_container;
                break;
            case 2:
                bgRes = R.color.tertiary_container;
                fgRes = R.color.on_tertiary_container;
                break;
            default:
                bgRes = R.color.primary_container;
                fgRes = R.color.on_primary_container;
                break;
        }
        tvAvatar.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(ctx, bgRes)));
        tvAvatar.setTextColor(ContextCompat.getColor(ctx, fgRes));
    }
}
