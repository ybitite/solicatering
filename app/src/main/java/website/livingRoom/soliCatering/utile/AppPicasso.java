package website.livingRoom.soliCatering.utile;

import android.annotation.SuppressLint;



import com.squareup.picasso.OkHttp3Downloader;
import com.squareup.picasso.Picasso;

import java.security.KeyManagementException;

import okhttp3.OkHttpClient;
import website.livingRoom.soliCatering.BuildConfig;
import java.security.NoSuchAlgorithmException;

public abstract class AppPicasso {
    //FIELD
    /*DEFINED A SINGLETON, PREVENT MULTIPLE INSTANCES AT THE SAME TIME.*/
    //HOLDS THE APPLICATION CONTEXT ONLY (Helper.getContext()), NOT AN ACTIVITY: NO LEAK
    @SuppressLint("StaticFieldLeak")
    private static volatile Picasso INSTANCE;
    

    public static Picasso getInstance(){
        if(INSTANCE == null){
                try {
                    //THE TEST SERVER USES A SELF-SIGNED CERTIFICATE: THE "TRUST ALL" CLIENT IS ONLY USED IN DEBUG
                    //BUILDS. A RELEASE BUILD KEEPS THE NORMAL CERTIFICATE AND HOSTNAME CHECKS.
                    OkHttpClient client = BuildConfig.DEBUG ? AppOkHttpClient.getTrustAllCertsClient() : new OkHttpClient();
                    INSTANCE =new  Picasso.Builder(Helper.getContext()).downloader(new OkHttp3Downloader(client)).build();
                } catch (NoSuchAlgorithmException e) {
                    throw new RuntimeException(e);
                } catch (KeyManagementException e) {
                    throw new RuntimeException(e);
                }
        }
        return INSTANCE;
    }

}
