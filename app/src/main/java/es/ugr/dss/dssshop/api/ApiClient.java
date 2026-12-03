package es.ugr.dss.dssshop.api;

import android.os.Build;
import android.util.Log;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 he redefinido esta clase pues he tenido problemas con mi tarjeta grafica por eso
 valide si es ejecuta en emulador o en celular por USB
 */
public class ApiClient {

    private static final String TAG = "ApiClient";
    private static final int PORT = 8080;

    private static final String EMULATOR_URL = "http://10.0.2.2:" + PORT + "/";
    private static final String DEVICE_URL = "http://localhost:" + PORT + "/";

    /**aqui se selecciona la url segun el entorno que ejecute el programa*/
    public static final String BASE_URL = isEmulator() ? EMULATOR_URL : DEVICE_URL;

    private static final Retrofit retrofit = new Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build();

    static {
        Log.i(TAG, (isEmulator() ? "Emulador" : "Dispositivo físico") + " detectado. Servidor: " + BASE_URL);
    }

    private ApiClient() {
    }

    public static ApiProduct getApiProduct() {
        return retrofit.create(ApiProduct.class);
    }

    /**para las apis de otros pasos */
    public static <T> T create(Class<T> api) {
        return retrofit.create(api);
    }

    /**true por si la app se ejecuta en un emulador*/
    public static boolean isEmulator() {
        return Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.FINGERPRINT.contains("emulator")
                || Build.FINGERPRINT.contains("sdk_gphone")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for")
                || Build.MODEL.startsWith("sdk_gphone")
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu")
                || Build.PRODUCT.contains("sdk")
                || Build.PRODUCT.contains("emulator")
                || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"));
    }
}