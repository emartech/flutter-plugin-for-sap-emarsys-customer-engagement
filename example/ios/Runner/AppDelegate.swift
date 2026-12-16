import UIKit
import Flutter
import emarsys_sdk

class CustomDelegate: NSObject, UNUserNotificationCenterDelegate {
    
    func userNotificationCenter(_ center: UNUserNotificationCenter, didReceive response: UNNotificationResponse, withCompletionHandler completionHandler: @escaping () -> Void) {
        print("userNotificationCenter: didReceive: withCompletionHandler:")
    }
    
    func userNotificationCenter(_ center: UNUserNotificationCenter, willPresent notification: UNNotification, withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void) {
        print("userNotificationCenter: willPresent: withCompletionHandler:")
    }
    
    func userNotificationCenter(_ center: UNUserNotificationCenter, openSettingsFor notification: UNNotification?) {
        print("userNotificationCenter: openSettingsFor:")
    }
    
}

@main
@objc class AppDelegate: EmarsysAppDelegate, FlutterImplicitEngineDelegate {
    
    func didInitializeImplicitFlutterEngine(_ engineBridge: FlutterImplicitEngineBridge) {
        GeneratedPluginRegistrant.register(with: engineBridge.pluginRegistry)
    }
    
    override func notificationCenterDelegateDataSource() -> [UNUserNotificationCenterDelegate] {
        let customDelegate = CustomDelegate()
        let customDelegate2 = CustomDelegate()
        return [customDelegate, customDelegate2]
    }
    
}
