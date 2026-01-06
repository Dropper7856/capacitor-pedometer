import { WebPlugin } from '@capacitor/core';

import type {
  capacitorPedometerPlugin,
  PermissionStatus,
  AvailabilityStatus
} from './definitions';

export class capacitorPedometerWeb extends WebPlugin implements capacitorPedometerPlugin {

  async checkPermissions(): Promise<PermissionStatus> {
    // Web implementation - pedometer not available on web
    console.warn('Pedometer: checkPermissions is not available on web');
    return {
      pedometer: 'denied'
    };
  }

  async requestPermissions(): Promise<PermissionStatus> {
    // Web implementation - pedometer not available on web
    console.warn('Pedometer: requestPermissions is not available on web');
    return {
      pedometer: 'denied'
    };
  }

  async isAvailable(): Promise<AvailabilityStatus> {
    // Pedometer is not available on web
    return {
      available: false
    };
  }
}
