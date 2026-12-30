/*
 * Copyright 2026 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.kotlindemos

import android.graphics.Color
import android.os.Bundle
import android.widget.CheckBox
import android.widget.SeekBar
import com.example.common_ui.R
import com.example.common_ui.catalog.Complexity
import com.example.common_ui.catalog.Framework
import com.example.common_ui.catalog.Sample
import com.example.kotlindemos.utils.MapProvider
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.Circle
import com.google.android.gms.maps.model.CircleOptions
import com.google.android.gms.maps.model.Dash
import com.google.android.gms.maps.model.Gap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polygon
import com.google.android.gms.maps.model.PolygonOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions

@Sample(
    id = "com.example.kotlindemos.MapInteractionsDemoActivity",
    title = "Interactive Map Features",
    description = "Customizing markers, routes, and area overlays with map interactions.",
    category = "Markers & Overlays",
    complexity = Complexity.SIMPLE,
    tags = ["#maps", "#markers", "#polylines", "#overlays", "#interactions"],
    purpose = "Combines marker, route, and area overlay styling in one interactive map.",
    successCriteria = "Map taps add styled markers; controls and feature taps update map styling.",
    failureIndicators = "Map features do not update after interaction or overlays cannot be hidden.",
    framework = Framework.KOTLIN_VIEWS,
)
class MapInteractionsDemoActivity :
    SamplesBaseActivity(),
    OnMapReadyCallback,
    MapProvider {

    override lateinit var map: GoogleMap
    override var mapReady = false
    internal val markers = mutableListOf<Marker>()
    internal lateinit var route: Polyline
    internal lateinit var serviceArea: Polygon
    internal lateinit var radius: Circle

    private val center = LatLng(47.6062, -122.3321)
    private var markerHue = 210f
    private var routeColorIndex = 0
    private var overlayColorIndex = 0
    private val routeColors = intArrayOf(Color.BLUE, Color.MAGENTA, Color.RED, Color.GREEN)
    private val overlayColors = intArrayOf(
        Color.argb(70, 0, 150, 136),
        Color.argb(70, 156, 39, 176),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.map_interactions_demo)

        findViewById<SeekBar>(R.id.markerHueSeekBar).apply {
            max = 360
            progress = markerHue.toInt()
            setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                        markerHue = progress.toFloat()
                        markers.forEach { updateMarkerStyle(it) }
                    }

                    override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
                    override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
                },
            )
        }

        findViewById<SeekBar>(R.id.routeWidthSeekBar).apply {
            max = 20
            progress = 8
            setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(seekBar: SeekBar, progress: Int, fromUser: Boolean) {
                        if (::route.isInitialized) route.width = progress.coerceAtLeast(1).toFloat()
                    }

                    override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
                    override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
                },
            )
        }

        findViewById<CheckBox>(R.id.showOverlaysCheckBox).setOnCheckedChangeListener { _, visible ->
            if (::serviceArea.isInitialized) serviceArea.isVisible = visible
            if (::radius.isInitialized) radius.isVisible = visible
        }

        (supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment).getMapAsync(this)
        applyInsets(findViewById(R.id.map_container))
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        map.setContentDescription(getString(R.string.map_interactions_accessibility))
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(center, 13f))

        addMarker(LatLng(47.6094, -122.3422), "Pike Place Market")
        addMarker(LatLng(47.5998, -122.3344), "Seattle Library")

        route = map.addPolyline(
            PolylineOptions()
                .add(LatLng(47.5998, -122.3344), center, LatLng(47.6094, -122.3422))
                .color(routeColors[routeColorIndex])
                .width(findViewById<SeekBar>(R.id.routeWidthSeekBar).progress.toFloat())
                .pattern(listOf(Dash(24f), Gap(12f)))
                .clickable(true),
        )
        serviceArea = map.addPolygon(
            PolygonOptions()
                .add(
                    LatLng(47.6125, -122.3370),
                    LatLng(47.6125, -122.3270),
                    LatLng(47.6050, -122.3270),
                    LatLng(47.6050, -122.3370),
                )
                .strokeColor(Color.rgb(0, 105, 92))
                .strokeWidth(3f)
                .fillColor(overlayColors[overlayColorIndex])
                .clickable(true),
        )
        radius = map.addCircle(
            CircleOptions()
                .center(LatLng(47.6062, -122.3200))
                .radius(350.0)
                .strokeColor(Color.rgb(0, 105, 92))
                .strokeWidth(3f)
                .fillColor(overlayColors[overlayColorIndex])
                .clickable(true),
        )
        val overlaysVisible = findViewById<CheckBox>(R.id.showOverlaysCheckBox).isChecked
        serviceArea.isVisible = overlaysVisible
        radius.isVisible = overlaysVisible

        map.setOnMapClickListener { position ->
            addMarker(position, "Custom marker ${markers.size + 1}")
        }
        map.setOnMarkerClickListener { _ ->
            markerHue = (markerHue + 45f) % 360f
            findViewById<SeekBar>(R.id.markerHueSeekBar).progress = markerHue.toInt()
            false
        }
        map.setOnPolylineClickListener {
            routeColorIndex = (routeColorIndex + 1) % routeColors.size
            route.color = routeColors[routeColorIndex]
        }
        map.setOnPolygonClickListener {
            overlayColorIndex = (overlayColorIndex + 1) % overlayColors.size
            serviceArea.fillColor = overlayColors[overlayColorIndex]
        }
        map.setOnCircleClickListener {
            overlayColorIndex = (overlayColorIndex + 1) % overlayColors.size
            radius.fillColor = overlayColors[overlayColorIndex]
        }
        mapReady = true
    }

    private fun addMarker(position: LatLng, title: String) {
        map.addMarker(
            MarkerOptions()
                .position(position)
                .title(title)
                .draggable(true)
                .icon(BitmapDescriptorFactory.defaultMarker(markerHue)),
        )?.also {
            it.tag = markerHue
            markers.add(it)
        }
    }

    private fun updateMarkerStyle(marker: Marker) {
        marker.setIcon(BitmapDescriptorFactory.defaultMarker(markerHue))
        marker.tag = markerHue
    }
}
