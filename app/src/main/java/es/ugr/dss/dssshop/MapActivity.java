package es.ugr.dss.dssshop;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.api.WarehouseApi;
import es.ugr.dss.dssshop.model.Warehouse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap map;
    private TextView txtInfo;
    private FusedLocationProviderClient locationClient;

    private final List<Warehouse> warehouses = new ArrayList<>();
    private final List<Marker> markers = new ArrayList<>();
    private Location userLocation;
    private Warehouse selected;

    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                if (hasLocationPermission()) {
                    enableMyLocation();
                } else {
                    txtInfo.setText("se muestran los almacenes");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        txtInfo = findViewById(R.id.txtMapInfo);
        Button btnBack = findViewById(R.id.btnMapBack);
        Button btnDirections = findViewById(R.id.btnDirections);

        locationClient = LocationServices.getFusedLocationProviderClient(this);

        btnBack.setOnClickListener(v -> finish());

        btnDirections.setOnClickListener(v -> {
            if (selected == null) {
                Toast.makeText(this, "Toca un almacen en el mapa", Toast.LENGTH_SHORT).show();
            } else {
                openDirections(selected);
            }
        });

        //llama al mapa cuando este listo
        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        map = googleMap;
        map.getUiSettings().setZoomControlsEnabled(true);


        map.setOnMarkerClickListener(marker -> {
            selected = (Warehouse) marker.getTag();
            return false;
        });
        //muestra la ruta directaa
        map.setOnInfoWindowClickListener(marker -> openDirections((Warehouse) marker.getTag()));

        loadWarehouses();

        if (hasLocationPermission()) {
            enableMyLocation();
        } else {
            permissionLauncher.launch(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION});
        }
    }

    private boolean hasLocationPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    //posicion actual del movil
    @SuppressLint("MissingPermission")
    private void enableMyLocation() {
        if (map == null) {
            return;
        }
        map.setMyLocationEnabled(true);
        locationClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener(location -> {
                    if (location == null) {
                        txtInfo.setText("No se pudo obtener tu ubicación. ¿Está activada la ubicación del móvil?");
                        return;
                    }
                    userLocation = location;
                    updateDistances();
                });
    }


    private void loadWarehouses() {
        ApiClient.create(WarehouseApi.class).getWarehouses().enqueue(new Callback<List<Warehouse>>() {
            @Override
            public void onResponse(Call<List<Warehouse>> call, Response<List<Warehouse>> response) {
                if (!response.isSuccessful() || response.body() == null || response.body().isEmpty()) {
                    txtInfo.setText("No hay almacenes disponibles (HTTP " + response.code() + ")");
                    return;
                }
                warehouses.clear();
                warehouses.addAll(response.body());
                addMarkers();
                updateDistances();
            }

            @Override
            public void onFailure(Call<List<Warehouse>> call, Throwable t) {
                txtInfo.setText("Error de conexión: " + t.getMessage());
            }
        });
    }

    private void addMarkers() {
        map.clear();
        markers.clear();
        for (Warehouse w : warehouses) {
            Marker m = map.addMarker(new MarkerOptions()
                    .position(new LatLng(w.getLatitude(), w.getLongitude()))
                    .title(w.getName())
                    .snippet(w.getAddress()));
            if (m != null) {
                m.setTag(w);
                markers.add(m);
            }
        }
        txtInfo.setText(warehouses.size() + " almacenes. Toca uno para ver los detalles.");
        fitCamera();
    }


    private void updateDistances() {
        if (userLocation == null || markers.isEmpty()) {
            return;
        }
        Marker nearest = null;
        float nearestMeters = Float.MAX_VALUE;
        float[] result = new float[1];

        for (Marker m : markers) {
            Warehouse w = (Warehouse) m.getTag();
            Location.distanceBetween(userLocation.getLatitude(), userLocation.getLongitude(),
                    w.getLatitude(), w.getLongitude(), result);
            m.setSnippet("A " + formatDistance(result[0]) + " · " + w.getOpeningHours());
            m.setIcon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED));
            if (result[0] < nearestMeters) {
                nearestMeters = result[0];
                nearest = m;
            }
        }

        if (nearest != null) {
            nearest.setIcon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));
            selected = (Warehouse) nearest.getTag();
            txtInfo.setText("Almacén más cercano: " + selected.getName()
                    + " (" + formatDistance(nearestMeters) + ")");
            nearest.showInfoWindow();
        }
        fitCamera();
    }


    private void fitCamera() {
        if (map == null || warehouses.isEmpty()) {
            return;
        }
        LatLngBounds.Builder bounds = new LatLngBounds.Builder();
        for (Warehouse w : warehouses) {
            bounds.include(new LatLng(w.getLatitude(), w.getLongitude()));
        }
        if (userLocation != null) {
            bounds.include(new LatLng(userLocation.getLatitude(), userLocation.getLongitude()));
        }
        try {
            map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds.build(), 150));
        } catch (IllegalStateException e) {
            // el mapa aún no tiene tamaño: centramos en el primer almacén
            Warehouse first = warehouses.get(0);
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(
                    new LatLng(first.getLatitude(), first.getLongitude()), 12));
        }
    }


    private void openDirections(Warehouse w) {
        Uri uri = Uri.parse(String.format(Locale.US,
                "https://www.google.com/maps/dir/?api=1&destination=%f,%f&travelmode=driving",
                w.getLatitude(), w.getLongitude()));
        startActivity(new Intent(Intent.ACTION_VIEW, uri));
    }

    private String formatDistance(float meters) {
        return meters < 1000
                ? String.format(Locale.getDefault(), "%d m", Math.round(meters))
                : String.format(Locale.getDefault(), "%.1f km", meters / 1000);
    }
}