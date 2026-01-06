import Foundation
import Capacitor

/**
 * Please read the Capacitor iOS Plugin Development Guide
 * here: https://capacitorjs.com/docs/plugins/ios
 */
@objc(capacitorPedometerPlugin)
public class capacitorPedometerPlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "capacitorPedometerPlugin"
    public let jsName = "capacitorPedometer"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "checkPermissions", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "requestPermissions", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "isAvailable", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "addListener", returnType: CAPPluginReturnCallback),
        CAPPluginMethod(name: "removeAllListeners", returnType: CAPPluginReturnPromise)
    ]
    private var implementation: capacitorPedometer?

    override public func load() {
        implementation = capacitorPedometer(plugin: self)
    }

    @objc func checkPermissions(_ call: CAPPluginCall) {
        guard let impl = implementation else {
            call.reject("Plugin not initialized")
            return
        }

        let status = impl.checkPermissions()
        call.resolve([
            "pedometer": status
        ])
    }

    @objc func requestPermissions(_ call: CAPPluginCall) {
        guard let impl = implementation else {
            call.reject("Plugin not initialized")
            return
        }

        impl.requestPermissions { status in
            call.resolve([
                "pedometer": status
            ])
        }
    }

    @objc func isAvailable(_ call: CAPPluginCall) {
        guard let impl = implementation else {
            call.reject("Plugin not initialized")
            return
        }

        call.resolve([
            "available": impl.isAvailable()
        ])
    }

    @objc override public func addListener(_ call: CAPPluginCall) {
        super.addListener(call)
        // Start listening when first listener is added
        implementation?.startListening()
    }

    @objc override public func removeAllListeners(_ call: CAPPluginCall) {
        super.removeAllListeners(call)
        // Stop listening when all listeners are removed
        implementation?.stopListening()
        call.resolve()
    }

    func notifyMeasurement(data: [String: Any]) {
        notifyListeners("measurement", data: data)
    }

    deinit {
        implementation?.stopListening()
    }
}
