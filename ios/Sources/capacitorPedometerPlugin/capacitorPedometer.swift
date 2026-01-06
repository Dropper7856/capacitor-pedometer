import Foundation
import CoreMotion

@objc public class capacitorPedometer: NSObject {

    private let pedometer = CMPedometer()
    private weak var plugin: capacitorPedometerPlugin?
    private var isListening = false

    init(plugin: capacitorPedometerPlugin) {
        self.plugin = plugin
        super.init()
    }

    @objc public func checkPermissions() -> String {
        let status = CMPedometer.authorizationStatus()

        switch status {
        case .authorized:
            return "granted"
        case .denied, .restricted:
            return "denied"
        case .notDetermined:
            return "prompt"
        @unknown default:
            return "prompt"
        }
    }

    @objc public func requestPermissions(completion: @escaping (String) -> Void) {
        // On iOS, permissions are requested automatically when you start using the pedometer
        // We'll do a quick query to trigger the permission prompt
        let now = Date()
        pedometer.queryPedometerData(from: now, to: now) { (data, error) in
            DispatchQueue.main.async {
                let status = self.checkPermissions()
                completion(status)
            }
        }
    }

    @objc public func isAvailable() -> Bool {
        return CMPedometer.isStepCountingAvailable()
    }

    @objc public func startListening() {
        guard !isListening else { return }
        guard CMPedometer.isStepCountingAvailable() else {
            print("Pedometer: Step counting not available")
            return
        }

        isListening = true
        let startDate = Date()

        pedometer.startUpdates(from: startDate) { [weak self] (data, error) in
            guard let self = self, let data = data else {
                if let error = error {
                    print("Pedometer error: \(error.localizedDescription)")
                }
                return
            }

            let measurement: [String: Any] = [
                "steps": data.numberOfSteps.intValue,
                "distance": data.distance?.doubleValue ?? 0.0,
                "floorsAscended": data.floorsAscended?.intValue ?? 0,
                "floorsDescended": data.floorsDescended?.intValue ?? 0,
                "timestamp": Int(data.endDate.timeIntervalSince1970 * 1000)
            ]

            DispatchQueue.main.async {
                self.plugin?.notifyMeasurement(data: measurement)
            }
        }

        print("Pedometer: Started listening")
    }

    @objc public func stopListening() {
        guard isListening else { return }

        pedometer.stopUpdates()
        isListening = false
        print("Pedometer: Stopped listening")
    }
}
