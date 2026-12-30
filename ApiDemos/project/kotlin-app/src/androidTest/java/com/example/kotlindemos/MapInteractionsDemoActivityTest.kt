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

import android.widget.SeekBar
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.common_ui.R
import com.example.kotlindemos.utils.MapDemoActivityTest
import com.google.android.gms.maps.model.LatLng
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MapInteractionsDemoActivityTest :
    MapDemoActivityTest<MapInteractionsDemoActivity>(MapInteractionsDemoActivity::class.java) {

    @Test
    fun mapStartsWithCustomMarkersRouteAndAreaOverlays() {
        scenario.onActivity { activity ->
            assertThat(activity.markers).hasSize(2)
            assertThat(activity.route.width).isEqualTo(8f)
            assertThat(activity.serviceArea.isVisible).isTrue()
            assertThat(activity.radius.isVisible).isTrue()
        }
    }

    @Test
    fun mapTapAddsMarkerUsingSelectedHue() {
        scenario.onActivity { activity ->
            activity.findViewById<SeekBar>(R.id.markerHueSeekBar).progress = 180
        }

        clickOnMapAt(LatLng(47.615, -122.32))

        scenario.onActivity { activity ->
            assertThat(activity.markers).hasSize(3)
            assertThat(activity.markers.last().tag).isEqualTo(180f)
        }
    }

    @Test
    fun controlsRestyleRouteAndToggleAreaOverlays() {
        scenario.onActivity { activity ->
            activity.findViewById<SeekBar>(R.id.routeWidthSeekBar).progress = 14
            assertThat(activity.route.width).isEqualTo(14f)
        }

        onView(withId(R.id.showOverlaysCheckBox)).perform(click())

        scenario.onActivity { activity ->
            assertThat(activity.serviceArea.isVisible).isFalse()
            assertThat(activity.radius.isVisible).isFalse()
        }
    }
}
