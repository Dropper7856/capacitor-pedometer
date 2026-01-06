import { registerPlugin } from '@capacitor/core';

import type { capacitorPedometerPlugin } from './definitions';

const capacitorPedometer = registerPlugin<capacitorPedometerPlugin>('capacitorPedometer', {
  web: () => import('./web').then((m) => new m.capacitorPedometerWeb()),
});

export * from './definitions';
export { capacitorPedometer };
