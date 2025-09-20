# VAST Video Ad Player

An Android application that accepts user input for a video ad tag URL and renders VAST XML in a video player with VAST support.

## Features

- Input field for VAST ad tag URL
- ExoPlayer integration with Google IMA SDK for VAST ad support
- Pre-filled sample VAST ad tag URL for testing
- Network service for fetching VAST XML
- Material Design UI

## Dependencies

- **ExoPlayer 2.19.1**: For video playback
- **Google IMA SDK 3.30.3**: For VAST ad support
- **Retrofit 2.9.0**: For network requests
- **Material Design Components**: For modern UI

## Usage

1. Launch the app
2. Enter a VAST ad tag URL (or use the pre-filled sample URL)
3. Tap "Load VAST Ad" to fetch and play the ad
4. The video player will render the VAST ad content

## Sample VAST URL

The app comes pre-filled with a Google DoubleClick sample VAST URL:
```
https://pubads.g.doubleclick.net/gampad/ads?iu=/21775744923/external/single_ad_samples&sz=640x480&cust_params=sample_ct%3Dlinear&ciu_szs=300x250%2C728x90&gdfp_req=1&output=vast&unviewed_position_start=1&env=vp&impl=s&correlator=
```

## Build Instructions

1. Open the project in Android Studio
2. Sync Gradle files
3. Build and run on an Android device or emulator (API 21+)

## Architecture

- `MainActivity`: Main activity with UI and player initialization
- `VastService`: Network service for fetching VAST XML content
- ExoPlayer with IMA extension handles VAST ad rendering automatically