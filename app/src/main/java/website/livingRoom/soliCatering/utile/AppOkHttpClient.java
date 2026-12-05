package website.livingRoom.soliCatering.utile;

import androidx.annotation.NonNull;

import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import okhttp3.OkHttpClient;

/**
 * DEBUG ONLY: OkHttp client that accepts any certificate and any host name, to load the pictures
 * of the local test server (self-signed certificate). Never use it for a release build:
 * it disables the protection against man-in-the-middle attacks.
 */
public class AppOkHttpClient {
    public static OkHttpClient getTrustAllCertsClient() throws NoSuchAlgorithmException, KeyManagementException {
        TrustManager[] trustManagers = new TrustManager[]{
            new X509TrustManager() {
                @Override
                public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
                    chain[0].checkValidity();
                }

                @Override
                public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
                    chain[0].checkValidity();
                }

                @Override
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }
            }
        };

        OkHttpClient.Builder newBuilder = getNewBuilder(trustManagers);
        return newBuilder.build();
    }

    @NonNull
    private static OkHttpClient.Builder getNewBuilder(TrustManager[] trustManagers) throws NoSuchAlgorithmException, KeyManagementException {
        SSLContext sslContext = SSLContext.getInstance("SSL");
        sslContext.init(null, trustManagers,new java.security.SecureRandom());

        OkHttpClient.Builder newBuilder = new OkHttpClient.Builder();
        newBuilder.sslSocketFactory(sslContext.getSocketFactory(),(X509TrustManager) trustManagers[0]);
        newBuilder.hostnameVerifier((hostname, session) -> true);
        return newBuilder;
    }
}
