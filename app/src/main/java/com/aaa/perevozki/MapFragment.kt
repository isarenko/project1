package com.aaa.perevozki

import android.os.Bundle
import androidx.fragment.app.Fragment
import com.yandex.mapkit.mapview.MapView
import com.yandex.mapkit.geometry.Point
import com.yandex.mapkit.map.CameraPosition
import com.yandex.mapkit.MapKitFactory

class MapFragment : Fragment(R.layout.fragment_map) {

    private lateinit var mapView: MapView

    override fun onViewCreated(view: android.view.View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mapView = view.findViewById(R.id.mapview)

        // Устанавливаем начальное положение карты
        mapView.map.move(
            CameraPosition(
                Point(57.152985, 65.541227),
                17.0f,  // zoom
                150.0f,  // azimuth
                30.0f  // tilt
            )
        )
    }

    override fun onStart() {
        super.onStart()
        MapKitFactory.getInstance().onStart()
        mapView.onStart()
    }

    override fun onStop() {
        super.onStop()
        mapView.onStop()
        MapKitFactory.getInstance().onStop()
    }
}
