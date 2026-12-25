package ao.otimoangola.app;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.os.Handler;
import android.os.Looper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class GeocodificadorDestino {

    private static final ExecutorService EXECUTOR =
            Executors.newSingleThreadExecutor();

    private static final Handler MAIN =
            new Handler(Looper.getMainLooper());

    private GeocodificadorDestino() {
    }

    public interface Callback {
        void onResult(List<Address> resultados, Exception erro);
    }

    public static void geocodificar(
            Context context,
            String destino,
            Callback callback
    ) {
        String consulta = destino == null ? "" : destino.trim();

        if (consulta.isEmpty()) {
            entregar(callback, null,
                    new IllegalArgumentException("Introduz um destino."));
            return;
        }

        Context appContext = context.getApplicationContext();

        EXECUTOR.execute(() -> {
            if (!Geocoder.isPresent()) {
                entregar(callback, null,
                        new IOException("A geocodificação não está disponível neste dispositivo."));
                return;
            }

            try {
                Geocoder geocoder = new Geocoder(
                        appContext,
                        new Locale("pt", "AO")
                );

                @SuppressWarnings("deprecation")
                List<Address> encontrados =
                        geocoder.getFromLocationName(consulta, 5);

                List<Address> validos = new ArrayList<>();

                if (encontrados != null) {
                    for (Address address : encontrados) {
                        if (address != null
                                && address.hasLatitude()
                                && address.hasLongitude()
                                && Double.isFinite(address.getLatitude())
                                && Double.isFinite(address.getLongitude())
                                && address.getLatitude() >= -90
                                && address.getLatitude() <= 90
                                && address.getLongitude() >= -180
                                && address.getLongitude() <= 180) {
                            validos.add(address);
                        }
                    }
                }

                entregar(callback, validos, null);
            } catch (IOException | IllegalArgumentException e) {
                entregar(callback, null, e);
            } catch (RuntimeException e) {
                entregar(callback, null, e);
            }
        });
    }

    private static void entregar(
            Callback callback,
            List<Address> resultados,
            Exception erro
    ) {
        if (callback != null) {
            MAIN.post(() -> callback.onResult(resultados, erro));
        }
    }
}
