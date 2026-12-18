import 'package:emarsys_sdk/model/event.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/gestures.dart';
import 'package:flutter/rendering.dart';
import 'package:flutter/services.dart';
import 'package:flutter/widgets.dart';

class InlineInAppView extends StatelessWidget {
  final String viewId;
  final Function(Event)? onAppEvent;
  final Function? onCompleted;
  final Function? onClose;
  final bool androidUseVirtualDisplay;
  final String viewType = "inlineInAppView";
  final Map<String, String> creationParams;
  InlineInAppView({
    Key? key,
    required this.viewId,
    this.androidUseVirtualDisplay = false,
    this.onAppEvent,
    this.onCompleted,
    this.onClose,
  }) : creationParams = {"viewId": viewId},
       super(key: key);

  @override
  Widget build(BuildContext context) {
    switch (defaultTargetPlatform) {
      case TargetPlatform.android:
        if (androidUseVirtualDisplay) {
          return _buildAndroidVirtualDisplay();
        } else {
          return _buildAndroidHybridDisplay();
        }
      case TargetPlatform.iOS:
        return _buildIOSDisplay();
      default:
        throw UnsupportedError("Unsupported platform view");
    }
  }

  Widget _buildAndroidVirtualDisplay() {
    return AndroidView(
      viewType: viewType,
      layoutDirection: TextDirection.ltr,
      creationParams: creationParams,
      onPlatformViewCreated: _onPlatformViewCreated,
      creationParamsCodec: const StandardMessageCodec(),
    );
  }

  Widget _buildAndroidHybridDisplay() {
    return PlatformViewLink(
      viewType: viewType,
      surfaceFactory:
          (BuildContext context, PlatformViewController controller) {
            return AndroidViewSurface(
              controller: controller as AndroidViewController,
              gestureRecognizers:
                  const <Factory<OneSequenceGestureRecognizer>>{},
              hitTestBehavior: PlatformViewHitTestBehavior.opaque,
            );
          },
      onCreatePlatformView: (PlatformViewCreationParams params) {
        return PlatformViewsService.initSurfaceAndroidView(
            id: params.id,
            viewType: viewType,
            layoutDirection: TextDirection.ltr,
            creationParams: creationParams,
            creationParamsCodec: const StandardMessageCodec(),
          )
          ..addOnPlatformViewCreatedListener((id) {
            _onPlatformViewCreated(id);
          })
          ..addOnPlatformViewCreatedListener(params.onPlatformViewCreated)
          ..create();
      },
    );
  }

  Widget _buildIOSDisplay() {
    return UiKitView(
      viewType: viewType,
      layoutDirection: TextDirection.ltr,
      onPlatformViewCreated: _onPlatformViewCreated,
      creationParams: creationParams,
      creationParamsCodec: const StandardMessageCodec(),
    );
  }

  void _onPlatformViewCreated(int id) {
    registerOnCloseListener(id);
    registerOnCompletedListener(id);
    registerOnAppEventListener(id);
  }

  @visibleForTesting
  void registerOnCloseListener(int id) {
    EventChannel? eventChannel = EventChannel("inlineInAppViewOnClose$id");
    eventChannel
        .receiveBroadcastStream()
        .listen((event) {
          onClose?.call();
        })
        .onError((error) {
          print(error);
        });
  }

  @visibleForTesting
  void registerOnCompletedListener(int id) {
    EventChannel? eventChannel = EventChannel("inlineInAppViewOnCompleted$id");
    eventChannel
        .receiveBroadcastStream()
        .listen((event) {
          onCompleted?.call();
        })
        .onError((error) {
          print(error);
        });
  }

  @visibleForTesting
  void registerOnAppEventListener(int id) {
    EventChannel? eventChannel = EventChannel("inlineInAppViewOnAppEvent$id");
    eventChannel
        .receiveBroadcastStream()
        .listen((event) {
          onAppEvent?.call(
            Event(
              name: event["name"],
              payload: Map<String, dynamic>.from(event["payload"]),
            ),
          );
        })
        .onError((error) {
          print(error);
        });
  }
}
