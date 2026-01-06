export interface capacitorPedometerPlugin {
  echo(options: { value: string }): Promise<{ value: string }>;
}
