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
package com.example.mapdemo;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.SeekBar;
import com.example.common_ui.R;
import com.example.common_ui.catalog.Complexity;
import com.example.common_ui.catalog.Framework;
import com.example.common_ui.catalog.Sample;
import com.example.mapdemo.utils.MapProvider;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.Dash;
import com.google.android.gms.maps.model.Gap;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polygon;
import com.google.android.gms.maps.model.PolygonOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;
import java.util.ArrayList;
import java.util.List;

@Sample(
        id = "com.example.mapdemo.MapInteractionsDemoActivity",
        title = "Interactive Map Features",
        description = "Customizing markers, routes, and area overlays with map interactions.",
        category = "Markers & Overlays",
        complexity = Complexity.SIMPLE,
        tags = {"#maps", "#markers", "#polylines", "#overlays", "#interactions"},
        purpose = "Combines marker, route, and area overlay styling in one interactive map.",
        successCriteria = "Map taps add styled markers; controls and feature taps update map styling.",
        failureIndicators = "Map features do not update after interaction or overlays cannot be hidden.",
        framework = Framework.JAVA_VIEWS)
public class MapInteractionsDemoActivity extends SamplesBaseActivity
        implements OnMapReadyCallback, MapProvider {

    private static final LatLng CENTER = new LatLng(47.6062, -122.3321);
    private static final int[] ROUTE_COLORS = {Color.BLUE, Color.MAGENTA, Color.RED, Color.GREEN};
    private static final int[] OVERLAY_COLORS = {
        Color.argb(70, 0, 150, 136), Color.argb(70, 156, 39, 176)
    };

    final List<Marker> markers = new ArrayList<>();
    private GoogleMap map;
    private boolean mapReady;
    private Polyline route;
    private Polygon serviceArea;
    private Circle radius;
    private float markerHue = 210f;
    private int routeColorIndex;
    private int overlayColorIndex;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.map_interactions_demo);

        SeekBar markerHueSeekBar = findViewById(R.id.markerHueSeekBar);
        markerHueSeekBar.setMax(360);
        markerHueSeekBar.setProgress((int) markerHue);
        markerHueSeekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        markerHue = progress;
                        for (Marker marker : markers) {
                            updateMarkerStyle(marker);
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
                });

        SeekBar routeWidthSeekBar = findViewById(R.id.routeWidthSeekBar);
        routeWidthSeekBar.setMax(20);
        routeWidthSeekBar.setProgress(8);
        routeWidthSeekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        if (route != null) {
                            route.setWidth(Math.max(1, progress));
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
                });

        CheckBox showOverlaysCheckBox = findViewById(R.id.showOverlaysCheckBox);
        showOverlaysCheckBox.setOnCheckedChangeListener(
                (buttonView, visible) -> {
                    if (serviceArea != null) {
                        serviceArea.setVisible(visible);
                    }
                    if (radius != null) {
                        radius.setVisible(visible);
                    }
                });

        SupportMapFragment mapFragment =
                (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
        applyInsets(findViewById(R.id.map_container));
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        map = googleMap;
        map.setContentDescription(getString(R.string.map_interactions_accessibility));
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(CENTER, 13f));

        addMarker(new LatLng(47.6094, -122.3422), "Pike Place Market");
        addMarker(new LatLng(47.5998, -122.3344), "Seattle Library");

        route =
                map.addPolyline(
                        new PolylineOptions()
                                .add(
                                        new LatLng(47.5998, -122.3344),
                                        CENTER,
                                        new LatLng(47.6094, -122.3422))
                                .color(ROUTE_COLORS[routeColorIndex])
                                .width(((SeekBar) findViewById(R.id.routeWidthSeekBar)).getProgress())
                                .pattern(List.of(new Dash(24f), new Gap(12f)))
                                .clickable(true));
        serviceArea =
                map.addPolygon(
                        new PolygonOptions()
                                .add(
                                        new LatLng(47.6125, -122.3370),
                                        new LatLng(47.6125, -122.3270),
                                        new LatLng(47.6050, -122.3270),
                                        new LatLng(47.6050, -122.3370))
                                .strokeColor(Color.rgb(0, 105, 92))
                                .strokeWidth(3f)
                                .fillColor(OVERLAY_COLORS[overlayColorIndex])
                                .clickable(true));
        radius =
                map.addCircle(
                        new CircleOptions()
                                .center(new LatLng(47.6062, -122.3200))
                                .radius(350.0)
                                .strokeColor(Color.rgb(0, 105, 92))
                                .strokeWidth(3f)
                                .fillColor(OVERLAY_COLORS[overlayColorIndex])
                                .clickable(true));
        boolean overlaysVisible = ((CheckBox) findViewById(R.id.showOverlaysCheckBox)).isChecked();
        serviceArea.setVisible(overlaysVisible);
        radius.setVisible(overlaysVisible);

        map.setOnMapClickListener(
                position -> addMarker(position, "Custom marker " + (markers.size() + 1)));
        map.setOnMarkerClickListener(
                marker -> {
                    markerHue = (markerHue + 45f) % 360f;
                    ((SeekBar) findViewById(R.id.markerHueSeekBar)).setProgress((int) markerHue);
                    return false;
                });
        map.setOnPolylineClickListener(
                clickedRoute -> {
                    routeColorIndex = (routeColorIndex + 1) % ROUTE_COLORS.length;
                    route.setColor(ROUTE_COLORS[routeColorIndex]);
                });
        map.setOnPolygonClickListener(
                clickedPolygon -> {
                    overlayColorIndex = (overlayColorIndex + 1) % OVERLAY_COLORS.length;
                    serviceArea.setFillColor(OVERLAY_COLORS[overlayColorIndex]);
                });
        map.setOnCircleClickListener(
                clickedCircle -> {
                    overlayColorIndex = (overlayColorIndex + 1) % OVERLAY_COLORS.length;
                    radius.setFillColor(OVERLAY_COLORS[overlayColorIndex]);
                });
        mapReady = true;
    }

    private void addMarker(LatLng position, String title) {
        Marker marker =
                map.addMarker(
                        new MarkerOptions()
                                .position(position)
                                .title(title)
                                .draggable(true)
                                .icon(BitmapDescriptorFactory.defaultMarker(markerHue)));
        if (marker != null) {
            marker.setTag(markerHue);
            markers.add(marker);
        }
    }

    private void updateMarkerStyle(Marker marker) {
        marker.setIcon(BitmapDescriptorFactory.defaultMarker(markerHue));
        marker.setTag(markerHue);
    }

    @Override
    public GoogleMap getMap() {
        return map;
    }

    @Override
    public boolean isMapReady() {
        return mapReady;
    }
}
