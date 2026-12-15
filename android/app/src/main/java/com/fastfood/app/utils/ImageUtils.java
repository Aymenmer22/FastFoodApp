package com.fastfood.app.utils;

import android.content.Context;
import android.widget.ImageView;

import com.bumptech.glide.Glide;

import java.text.Normalizer;

/**
 * Charge l'image d'un produit ou d'une categorie :
 *  1. si une URL est renseignee (photo envoyee par l'admin), elle est utilisee ;
 *  2. sinon, image integree a l'application (res/drawable-nodpi/p_<nom>.webp ou c_<nom>.webp) ;
 *  3. sinon, l'image par defaut (placeholder).
 */
public final class ImageUtils {

    private ImageUtils() {}

    public static void loadProduit(Context context, ImageView view, String nom, String url) {
        load(context, view, "p_", nom, url, android.R.drawable.ic_menu_gallery);
    }

    public static void loadCategorie(Context context, ImageView view, String nom, String url) {
        load(context, view, "c_", nom, url, android.R.drawable.ic_menu_gallery);
    }

    private static void load(Context context, ImageView view, String prefix,
                             String nom, String url, int placeholder) {
        if (url != null && !url.trim().isEmpty()) {
            Glide.with(context).load(url).placeholder(placeholder).into(view);
            return;
        }
        int resId = findDrawable(context, prefix, nom);
        if (resId != 0) {
            Glide.with(context).load(resId).into(view);
        } else {
            view.setImageResource(placeholder);
        }
    }

    // "Coca-Cola 33cl" -> "coca_cola_33cl"
    static String slug(String nom) {
        if (nom == null) return "";
        String s = Normalizer.normalize(nom, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return s.toLowerCase().replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
    }

    private static int findDrawable(Context context, String prefix, String nom) {
        String name = prefix + slug(nom);
        return context.getResources().getIdentifier(name, "drawable", context.getPackageName());
    }
}
