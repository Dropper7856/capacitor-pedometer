# Capacitor Pedometer Plugin

A Capacitor plugin for accessing pedometer (step counter) functionality on iOS and Android devices.

## Features

- ✅ Check and request pedometer permissions
- ✅ Check device pedometer availability
- ✅ Real-time step counting
- ✅ Distance tracking
- ✅ Floor counting (iOS only)
- ✅ Event-based updates

## Install

```bash
npm install capacitor-pedometer
npx cap sync
```

## Platform Support

- ✅ iOS (using CoreMotion)
- ✅ Android (using Sensor API)
- ❌ Web (not available)

## Configuration

### iOS

Add the following to your `Info.plist`:

```xml
<key>NSMotionUsageDescription</key>
<string>We need access to your motion data to count steps</string>
```

### Android

The plugin automatically adds the required permission:
- `android.permission.ACTIVITY_RECOGNITION` (Android 10+)

## API

### checkPermissions()

Check the current permission status.

```typescript
import { capacitorPedometer } from 'capacitor-pedometer';

const status = await capacitorPedometer.checkPermissions();
console.log(status.pedometer); // 'granted', 'denied', 'prompt', or 'limited'
```

### requestPermissions()

Request permission to access the pedometer.

```typescript
const status = await capacitorPedometer.requestPermissions();
console.log(status.pedometer);
```

### isAvailable()

Check if pedometer functionality is available on the device.

```typescript
const result = await capacitorPedometer.isAvailable();
console.log(result.available); // true or false
```

### addListener('measurement', callback)

Listen for pedometer measurements.

```typescript
import { capacitorPedometer, PedometerMeasurement } from 'capacitor-pedometer';

const listener = await capacitorPedometer.addListener(
  'measurement',
  (data: PedometerMeasurement) => {
    console.log('Steps:', data.steps);
    console.log('Distance (meters):', data.distance);
    console.log('Floors ascended:', data.floorsAscended);
    console.log('Floors descended:', data.floorsDescended);
    console.log('Timestamp:', data.timestamp);
  }
);

// Remove listener when done
await listener.remove();
```

### removeAllListeners()

Remove all listeners.

```typescript
await capacitorPedometer.removeAllListeners();
```

## Interfaces

### PermissionStatus

```typescript
interface PermissionStatus {
  pedometer: 'granted' | 'denied' | 'prompt' | 'limited';
}
```

### AvailabilityStatus

```typescript
interface AvailabilityStatus {
  available: boolean;
}
```

### PedometerMeasurement

```typescript
interface PedometerMeasurement {
  steps: number;              // Number of steps taken
  distance: number;           // Distance in meters
  floorsAscended: number;     // Number of floors ascended (iOS only, 0 on Android)
  floorsDescended: number;    // Number of floors descended (iOS only, 0 on Android)
  timestamp: number;          // Unix timestamp in milliseconds
}
```

## Example Usage

```typescript
import { capacitorPedometer } from '@donovandb/capacitor-pedometer';

async function startPedometer() {
  // Check if available
  const { available } = await capacitorPedometer.isAvailable();
  if (!available) {
    console.log('Pedometer not available on this device');
    return;
  }

  // Check permissions
  let status = await capacitorPedometer.checkPermissions();
  
  if (status.pedometer !== 'granted') {
    // Request permissions
    status = await capacitorPedometer.requestPermissions();
    
    if (status.pedometer !== 'granted') {
      console.log('Permission denied');
      return;
    }
  }

  // Start listening
  const listener = await capacitorPedometer.addListener('measurement', (data) => {
    console.log(`Steps: ${data.steps}, Distance: ${data.distance.toFixed(2)}m`);
  });

  // Stop listening after 1 minute
  setTimeout(async () => {
    await listener.remove();
    console.log('Stopped listening');
  }, 60000);
}

startPedometer();
```

## Notes

- **Android**: Uses `TYPE_STEP_COUNTER` sensor which provides cumulative steps since device boot. The plugin tracks steps from when listening starts.
- **iOS**: Uses `CMPedometer` which provides real-time step updates with more detailed information including floors.
- **Distance calculation**: On Android, distance is approximated (steps × 0.762 meters). On iOS, the system provides accurate distance.
- **Background updates**: The listener continues to work when the app is in the foreground. For background tracking, additional configuration is required.

## License

MIT

