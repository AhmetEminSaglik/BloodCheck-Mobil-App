import 'package:bloodcheck/util/ProductColor.dart';
import 'package:flutter_local_notifications/flutter_local_notifications.dart';
import 'package:logger/logger.dart';

class CustomNotificationUtil {
  static var log = Logger(printer: PrettyPrinter(colors: false));

  static final _flp = FlutterLocalNotificationsPlugin();

  static Future<void> initialize() async {
    var androidSetup =
        const AndroidInitializationSettings("@mipmap/ic_launcher");
    var iosSetup = const DarwinInitializationSettings();
    var instalationSetup =
        InitializationSettings(android: androidSetup, iOS: iosSetup);
    await _flp.initialize(
      settings: instalationSetup,
      onDidReceiveNotificationResponse: _selectNotification,
    );
  }

  static Future<void> _selectNotification(
      NotificationResponse notificationResponse) async {
    var payload = notificationResponse.payload;
    if (payload != null) {
      // log.i("Notification is selected $payload");
    }
  }

  static Future<void> showNotification(String title, String msg) async {
    // log.i("ShowNotification'a girdi");
    var androidNotificationDetail = AndroidNotificationDetails(
        // "channel Id", "channel Name",
        "0","general",
        channelDescription: "Demo channel description",
        priority: Priority.high,
        importance: Importance.max,
        color: ProductColor.redAccent,
        styleInformation: const DefaultStyleInformation(true, true));
    var iosNotificationDetail = const DarwinNotificationDetails();
    var notificationDetail = NotificationDetails(
        android: androidNotificationDetail, iOS: iosNotificationDetail);
    await _flp.show(
        id: 0,
        title: title,
        body: msg,
        notificationDetails: notificationDetail,
        payload: "Burayi ANLAMADIM ???");
  }
}
