package com.basic.diary.ui.compose

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresPermission
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.basic.diary.R
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.Locale

@Composable
fun LocationSection(
    latitudeChange: (Double) -> Unit,
    longitudeChange: (Double) -> Unit) {
    var latitude by rememberSaveable { mutableStateOf(0.0) }
    var longitude by rememberSaveable { mutableStateOf(0.0) }

    val locationPermissions = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )

    val context = LocalContext.current

    var hasLocationPermissions by remember {
        mutableStateOf(locationPermissions.all {
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
        })
    }

    val requestLocatePermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ){
        permissionsResultMap: Map<String, Boolean> ->
        val fineLocationGranted = permissionsResultMap[Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseLocationGranted = permissionsResultMap[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        hasLocationPermissions = fineLocationGranted && coarseLocationGranted
    }

    LaunchedEffect(hasLocationPermissions){
        if(hasLocationPermissions){
            getCurrentLocation(context) { lat, lon ->
                latitudeChange(lat)
                longitudeChange(lon)
                latitude = lat
                longitude = lon
                Log.d("Location", "Lokalizacja uzyskana po przyznaniu uprawnień: Lat: $lat, Lon: $lon")
            }
        }else{
            requestLocatePermission.launch(locationPermissions)
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = latitude.toString(),
            onValueChange = { latStr -> latitude = latStr.toDoubleOrNull() ?: 0.0 },
            modifier = Modifier.weight(1f),
            label = { Text(stringResource(R.string.latitude)) },
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next)
        )
        OutlinedTextField(
            value = longitude.toString(),
            onValueChange = { lonStr -> longitude = lonStr.toDoubleOrNull() ?: 0.0 },
            modifier = Modifier.weight(1f),
            label = { Text(stringResource(R.string.longitude)) },
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done)
        )
    }
    MiejscowoscDisplay(latitude, longitude)

}

@RequiresPermission(allOf = [Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION])
private fun getCurrentLocation(context: Context, callback: (Double, Double) -> Unit) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
    fusedLocationClient.lastLocation
        .addOnSuccessListener { location ->
            if (location != null) {
                val lat = location.latitude
                val long = location.longitude
                callback(lat, long)
            }else{
                Toast.makeText(context, "Błąd pobierania lokalizacji", Toast.LENGTH_LONG).show()
                callback(0.0, 0.0)
            }
        }
        .addOnFailureListener { exception ->
            Toast.makeText(context, "Błąd uprawnień lokalizacji", Toast.LENGTH_LONG).show()
            callback(0.0, 0.0)
        }
}


@Composable
fun MiejscowoscDisplay(latitude: Double, longitude: Double) {
    val context = LocalContext.current

    var miejscowoscText by remember { mutableStateOf<String?>(null) }
    var isLoadingLocality by remember { mutableStateOf(false) }

    LaunchedEffect(key1 = latitude, key2 = longitude) {
        if (latitude != 0.0 || longitude != 0.0) {
            isLoadingLocality = true
            Log.d("MiejscowoscDisplay", "Rozpoczynam pobieranie miejscowości dla: $latitude, $longitude")
            val wynik = getLocalityFromCoordinates(context, latitude, longitude)
            miejscowoscText = wynik
            isLoadingLocality = false
            Log.d("MiejscowoscDisplay", "Zakończono pobieranie, wynik: $wynik")
        } else {
            miejscowoscText = null
            isLoadingLocality = false
            Log.d("MiejscowoscDisplay", "Współrzędne to 0.0, 0.0 - resetuję miejscowość.")
        }
    }


    if (isLoadingLocality) {
        Text("Pobieranie miejscowości...")
    } else {
        if (miejscowoscText != null) {
            if (miejscowoscText!!.isEmpty()) {
                Text("Miejscowość nie została określona (puste pole).")
            } else {
                Text(miejscowoscText!!)
            }
        } else {
            Text("Nie udało się ustalić miejscowości.")
        }
    }
}
suspend fun getLocalityFromCoordinates(
    context: Context,
    latitude: Double,
    longitude: Double
): String? {
    if (!Geocoder.isPresent()) {
        Log.e("ReverseGeocoding", "Geocoder nie jest dostępny na tym urządzeniu.")
        return null
    }

    val geocoder = Geocoder(context, Locale("pl", "PL"))

    return try {
        val addresses: List<Address>? = withContext(Dispatchers.IO) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(latitude, longitude, 1)
                } else {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(latitude, longitude, 1)
                }
            } catch (e: IOException) {
                Log.e("ReverseGeocoding", "Błąd podczas pobierania adresu (IOException)", e)
                null
            } catch (e: IllegalArgumentException) {
                Log.e("ReverseGeocoding", "Nieprawidłowe współrzędne (IllegalArgumentException)", e)
                null
            } catch (e: Exception) {
                Log.e("ReverseGeocoding", "Nieoczekiwany błąd podczas geokodowania w withContext", e)
                null
            }
        }

        if (addresses != null && addresses.isNotEmpty()) {
            val address: Address = addresses[0]
            Log.d("ReverseGeocoding", "Znaleziony adres: Pełny adres: ${addressToString(address)}")

            val locality = address.locality
            if (locality != null) {
                Log.d("ReverseGeocoding", "Miejscowość (locality) znaleziona: $locality")
                locality
            } else {
                Log.w("ReverseGeocoding", "Pole 'locality' jest puste. Zwracam pusty ciąg znaków.")
                ""
            }
        } else {
            Log.w("ReverseGeocoding", "Nie znaleziono adresu dla podanych współrzędnych.")
            null
        }
    } catch (e: Exception) {
        Log.e("ReverseGeocoding", "Krytyczny błąd podczas operacji geokodowania poza withContext", e)
        null
    } as String?
}
fun addressToString(address: Address): String {
    val addressParts = mutableListOf<String?>()
    for (i in 0..address.maxAddressLineIndex) {
        addressParts.add(address.getAddressLine(i))
    }
    return addressParts.filterNotNull().joinToString(separator = "\n")
}