import type { PluginListenerHandle, PermissionState } from '@capacitor/core';

/**
 * Permission state for pedometer access
 */
export type PedometerPermissionState = PermissionState | 'limited';

/**
 * Permission status for pedometer
 */
export interface PermissionStatus {
  /**
   * Permission state for pedometer access
   */
  pedometer: PedometerPermissionState;
}

/**
 * Availability status for pedometer
 */
export interface AvailabilityStatus {
  /**
   * Whether the pedometer is available on this device
   */
  available: boolean;
}

/**
 * Pedometer measurement data
 */
export interface PedometerMeasurement {
  /**
   * Number of steps taken
   */
  steps: number;

  /**
   * Distance traveled in meters
   */
  distance: number;

  /**
   * Number of floors ascended
   */
  floorsAscended: number;

  /**
   * Number of floors descended
   */
  floorsDescended: number;

  /**
   * Timestamp of the measurement
   */
  timestamp: number;
}

export interface capacitorPedometerPlugin {
  /**
   * Check permission status for pedometer access
   */
  checkPermissions(): Promise<PermissionStatus>;

  /**
   * Request permission for pedometer access
   */
  requestPermissions(): Promise<PermissionStatus>;

  /**
   * Check if pedometer is available on this device
   */
  isAvailable(): Promise<AvailabilityStatus>;

  /**
   * Add a listener for pedometer measurements
   * @param eventName - The event name ('measurement')
   * @param listenerFunc - The callback function
   */
  addListener(
    eventName: 'measurement',
    listenerFunc: (data: PedometerMeasurement) => void
  ): Promise<PluginListenerHandle>;

  /**
   * Remove all listeners for this plugin
   */
  removeAllListeners(): Promise<void>;
}
