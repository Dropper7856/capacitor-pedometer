import { WebPlugin } from '@capacitor/core';

import type { capacitorPedometerPlugin } from './definitions';

export class capacitorPedometerWeb extends WebPlugin implements capacitorPedometerPlugin {
  async echo(options: { value: string }): Promise<{ value: string }> {
    console.log('ECHO', options);
    return options;
  }
}
