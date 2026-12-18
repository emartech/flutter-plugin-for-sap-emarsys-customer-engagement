// swift-tools-version: 5.9

import PackageDescription

let package = Package(
    name: "emarsys_sdk",
    platforms: [
        .iOS("17.0")
    ],
    products: [
        .library(name: "emarsys-sdk", targets: ["emarsys_sdk"])
    ],
    dependencies: [
        .package(name: "FlutterFramework", path: "../FlutterFramework"),
        .package(url: "https://github.com/emartech/ios-emarsys-sdk.git", .upToNextMinor(from: "3.11.0"))
    ],
    targets: [
        .target(
            name: "emarsys_sdk",
            dependencies: [
                .product(name: "FlutterFramework", package: "FlutterFramework"),
                .product(name: "EmarsysSDKLibrary", package: "ios-emarsys-sdk")
            ]
        )
    ]
)
