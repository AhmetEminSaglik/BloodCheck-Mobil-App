import 'package:bloodcheck/core/i18n/tr.dart';
import 'package:bloodcheck/util/CustomSnackBar.dart';
import 'package:bloodcheck/util/SharedPrefUtils.dart';
import 'package:flutter/material.dart';
import 'package:http/http.dart' as http;

/// Backend'in hata kodlarini tek yerde ele alir.
/// 401: oturum kapatilir ve login ekranina donulur. 403, 429 ve 5xx: kullaniciya mesaj gosterilir.
/// Diger kodlar (2xx, 400) cagirana birakilir; 400 mesajini ilgili sayfa kendisi gosterir.
class ApiErrorHandler {
  static final GlobalKey<NavigatorState> navigatorKey = GlobalKey<NavigatorState>();
  static final GlobalKey<ScaffoldMessengerState> messengerKey = GlobalKey<ScaffoldMessengerState>();

  static String get sessionExpiredMessage => tr("Your session has expired. Please log in again.");
  static String get forbiddenMessage => tr("You are not allowed to do this.");
  static String get tooManyRequestsMessage => tr("Too many requests. Please try again later.");
  static String get serverErrorMessage => tr("Server error. Please try again later.");
  static String get databaseResettingMessage => tr("Database is being reset. Please try again in a moment.");

  static void check(http.Response resp) {
    final int code = resp.statusCode;
    final String? msg = messageFor(code);
    if (msg == null) return;
    if (code == 401) {
      _handleUnauthorized();
    } else {
      _showMessage(msg);
    }
    throw ApiException(code, msg);
  }

  /// Ele alinan kodlar icin kullaniciya gosterilecek mesaj; digerleri icin null.
  static String? messageFor(int code) {
    if (code == 401) return sessionExpiredMessage;
    if (code == 403) return forbiddenMessage;
    if (code == 429) return tooManyRequestsMessage;
    if (code == 503) return databaseResettingMessage;
    if (code >= 500) return serverErrorMessage;
    return null;
  }

  static void _handleUnauthorized() {
    // Ayni anda giden birden fazla istek 401 alirsa oturumu sadece ilki kapatir.
    if (SharedPrefUtils.getToken().isEmpty) return;
    SharedPrefUtils.clearSession();
    navigatorKey.currentState?.popUntil((route) => route.isFirst);
    _showMessage(sessionExpiredMessage);
  }

  static void _showMessage(String msg) {
    final messenger = messengerKey.currentState;
    if (messenger == null) return;
    messenger.hideCurrentSnackBar();
    messenger.showSnackBar(CustomSnackBar.getSnackBar(msg));
  }
}

class ApiException implements Exception {
  final int statusCode;
  final String message;

  ApiException(this.statusCode, this.message);

  @override
  String toString() => "ApiException($statusCode): $message";
}
