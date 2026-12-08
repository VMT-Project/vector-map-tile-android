package com.vmtproject.vectormaptile

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.vmtproject.vectormaptile.databinding.ActivityMainBinding
import org.maplibre.android.MapLibre
import org.maplibre.android.camera.CameraPosition
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.RasterLayer
import org.maplibre.android.style.sources.RasterSource
import org.maplibre.android.style.sources.TileSet

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var mapLibreMap: MapLibreMap? = null

    companion object {
        private const val TILE_URL = "https://vmt-project.github.io/tiles/{z}/{x}/{y}.png"
        private const val SOURCE_ID = "vmt-kuningan-raster-source"
        private const val LAYER_ID = "vmt-kuningan-raster-layer"

        // Pusat Kabupaten Kuningan: Alun-Alun Kuningan / Taman Kota / Masjid Agung Syiarul Islam
        private val KUNINGAN_CENTER = LatLng(-6.9827, 108.4765)
        private val KUNINGAN_BOUNDS = LatLngBounds.from(
            -6.965,  // North
            108.500, // East
            -7.000,  // South
            108.455  // West
        )
        private const val DEFAULT_ZOOM = 14.5
        private const val MIN_ZOOM = 13.0
        private const val MAX_ZOOM = 16.5
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MapLibre.getInstance(this)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.mapView.onCreate(savedInstanceState)
        binding.mapView.getMapAsync { map ->
            mapLibreMap = map
            configureMap(map)
        }

        setupControls()
    }

    private fun configureMap(map: MapLibreMap) {
        val tileSet = TileSet("2.2.0", TILE_URL).apply {
            minZoom = 13f
            maxZoom = 16f
        }
        val rasterSource = RasterSource(SOURCE_ID, tileSet, 256)
        val rasterLayer = RasterLayer(LAYER_ID, SOURCE_ID)

        map.setStyle(
            Style.Builder()
                .withSource(rasterSource)
                .withLayer(rasterLayer)
        ) {
            map.setMinZoomPreference(MIN_ZOOM)
            map.setMaxZoomPreference(MAX_ZOOM)
            map.setLatLngBoundsForCameraTarget(KUNINGAN_BOUNDS)

            map.cameraPosition = CameraPosition.Builder()
                .target(KUNINGAN_CENTER)
                .zoom(DEFAULT_ZOOM)
                .build()

            map.uiSettings.apply {
                isCompassEnabled = true
                isAttributionEnabled = false
                isLogoEnabled = false
            }

            map.addOnCameraIdleListener {
                val z = map.cameraPosition.zoom
                binding.tvZoomStatus.text = String.format("Zoom: %.1f • vmt-project.github.io/tiles", z)
            }
        }
    }

    private fun setupControls() {
        binding.btnZoomIn.setOnClickListener {
            mapLibreMap?.let { map ->
                val targetZoom = (map.cameraPosition.zoom + 1.0).coerceAtMost(MAX_ZOOM)
                map.animateCamera(CameraUpdateFactory.zoomTo(targetZoom))
            }
        }

        binding.btnZoomOut.setOnClickListener {
            mapLibreMap?.let { map ->
                val targetZoom = (map.cameraPosition.zoom - 1.0).coerceAtLeast(MIN_ZOOM)
                map.animateCamera(CameraUpdateFactory.zoomTo(targetZoom))
            }
        }

        binding.btnRecenter.setOnClickListener {
            mapLibreMap?.animateCamera(
                CameraUpdateFactory.newCameraPosition(
                    CameraPosition.Builder()
                        .target(KUNINGAN_CENTER)
                        .zoom(DEFAULT_ZOOM)
                        .build()
                )
            )
        }
    }

    override fun onStart() {
        super.onStart()
        binding.mapView.onStart()
    }

    override fun onResume() {
        super.onResume()
        binding.mapView.onResume()
    }

    override fun onPause() {
        super.onPause()
        binding.mapView.onPause()
    }

    override fun onStop() {
        super.onStop()
        binding.mapView.onStop()
    }

    override fun onLowMemory() {
        super.onLowMemory()
        binding.mapView.onLowMemory()
    }

    override fun onDestroy() {
        super.onDestroy()
        binding.mapView.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        binding.mapView.onSaveInstanceState(outState)
    }
}
