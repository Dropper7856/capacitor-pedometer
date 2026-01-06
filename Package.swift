// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "CapacitorPedometer",
    platforms: [.iOS(.v15)],
    products: [
        .library(
            name: "CapacitorPedometer",
            targets: ["capacitorPedometerPlugin"])
    ],
    dependencies: [
        .package(url: "https://github.com/ionic-team/capacitor-swift-pm.git", from: "8.0.0")
    ],
    targets: [
        .target(
            name: "capacitorPedometerPlugin",
            dependencies: [
                .product(name: "Capacitor", package: "capacitor-swift-pm"),
                .product(name: "Cordova", package: "capacitor-swift-pm")
            ],
            path: "ios/Sources/capacitorPedometerPlugin"),
        .testTarget(
            name: "capacitorPedometerPluginTests",
            dependencies: ["capacitorPedometerPlugin"],
            path: "ios/Tests/capacitorPedometerPluginTests")
    ]
)