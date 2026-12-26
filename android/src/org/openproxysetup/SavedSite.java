package org.openproxysetup;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.nio.charset.StandardCharsets;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import org.json.JSONObject;
import org.json.JSONArray;
import java.util.ArrayList;
import java.util.List;

/** Device-local credentials. Keys never leave Android Keystore; backup is disabled. */
final class SavedSite {
    private static final String ALIAS = "ops.saved-site.v1";
    private static SecretKey key() throws Exception {
        KeyStore store = KeyStore.getInstance("AndroidKeyStore"); store.load(null);
        if (store.containsAlias(ALIAS)) return (SecretKey) store.getKey(ALIAS, null);
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        generator.init(new KeyGenParameterSpec.Builder(ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
        return generator.generateKey();
    }
    static final class Site {
        final String url,password,note,fallbackUrl;
        Site(String url,String password){this(url,password,"");}
        Site(String url,String password,String note){this(url,password,note,"");}
        Site(String url,String password,String note,String fallbackUrl){this.url=url;this.password=password;this.note=note;this.fallbackUrl=fallbackUrl;}
    }
    static List<Site> all(Context context)throws Exception {
        JSONObject data=read(context);List<Site> sites=new ArrayList<>();
        if(data==null)return sites;
        JSONArray rows=data.optJSONArray("sites");
        if(rows==null)rows=new JSONArray().put(data); // v1 single-site migration, encrypted format unchanged.
        for(int i=0;i<rows.length();i++){
            JSONObject row=rows.getJSONObject(i);String url=SiteAuth.adminUrl(row.optString("url"));
            if(url!=null&&sites.stream().noneMatch(s->s.url.equals(url)))sites.add(new Site(url,row.optString("password"),row.optString("note"),row.optString("fallbackUrl")));
        }
        return sites;
    }
    static void save(Context context,String url,String password)throws Exception {save(context,url,password,"");}
    static void save(Context context,String url,String password,String previousUrl)throws Exception {
        save(context,url,password,previousUrl,null);
    }
    static void save(Context context,String url,String password,String previousUrl,String note)throws Exception {
        List<Site> sites=all(context);
        String normalized=SiteAuth.adminUrl(url);
        if(normalized==null)throw new IllegalArgumentException("Invalid site address");
        String previous=SiteAuth.adminUrl(previousUrl);
        String fallback="";
        // A verified custom address remains preferred when the Pages fallback is opened again.
        for(Site site:sites)if(normalized.equals(site.fallbackUrl)) {normalized=site.url;fallback=site.fallbackUrl;break;}
        final String target=normalized;
        for(Site site:sites)if(site.url.equals(target)||site.url.equals(previous)) {
            if(fallback.isEmpty())fallback=site.fallbackUrl;
            if(note==null)note=site.note;
        }
        if(previous!=null&&!previous.equals(target)&&SiteAuth.domain(previous).endsWith(".pages.dev")
                &&!SiteAuth.domain(target).endsWith(".pages.dev"))fallback=previous;
        if(note==null) {
            note="";
        }
        final String alias=fallback;
        sites.removeIf(s->s.url.equals(target)||s.url.equals(previous)||s.url.equals(alias));
        sites.add(0,new Site(target,password,note,fallback));write(context,sites);
    }
    static void remove(Context context,String url)throws Exception {
        List<Site> sites=all(context);sites.removeIf(s->s.url.equals(url));write(context,sites);
    }
    private static void write(Context context,List<Site> sites)throws Exception {
        JSONArray rows=new JSONArray();
        for(Site site:sites)rows.put(new JSONObject().put("url",site.url).put("password",site.password).put("note",site.note).put("fallbackUrl",site.fallbackUrl));
        seal(context,"saved_site",new JSONObject().put("version",2).put("sites",rows));
    }
    static void seal(Context context,String store,JSONObject data)throws Exception {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding"); cipher.init(Cipher.ENCRYPT_MODE, key());
        byte[] plain = data.toString().getBytes(StandardCharsets.UTF_8);
        byte[] encrypted;
        try { encrypted = cipher.doFinal(plain); } finally { java.util.Arrays.fill(plain, (byte)0); }
        boolean saved = context.getSharedPreferences(store, Context.MODE_PRIVATE).edit()
                .putString("iv", Base64.encodeToString(cipher.getIV(), Base64.NO_WRAP))
                .putString("data", Base64.encodeToString(encrypted, Base64.NO_WRAP)).commit();
        if (!saved) throw new java.io.IOException("Unable to save site");
    }
    static JSONObject read(Context context) throws Exception {
        return unseal(context,"saved_site");
    }
    static JSONObject unseal(Context context,String store)throws Exception {
        android.content.SharedPreferences prefs = context.getSharedPreferences(store, Context.MODE_PRIVATE);
        String data = prefs.getString("data", null);
        if (data == null) return null;
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(128, Base64.decode(prefs.getString("iv", ""), Base64.NO_WRAP)));
        byte[] plain = cipher.doFinal(Base64.decode(data, Base64.NO_WRAP));
        try { return new JSONObject(new String(plain, StandardCharsets.UTF_8)); }
        finally { java.util.Arrays.fill(plain, (byte)0); }
    }
    static void clear(Context context) throws Exception {
        context.getSharedPreferences("resume",Context.MODE_PRIVATE).edit().clear().commit();
        if (!context.getSharedPreferences("saved_site", Context.MODE_PRIVATE).edit().clear().commit())
            throw new java.io.IOException("Unable to clear site");
    }
}
