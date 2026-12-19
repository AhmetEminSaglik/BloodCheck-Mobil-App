import 'package:bloodcheck/core/i18n/tr.dart';

class TooManyLoginAttemptsException implements Exception {
  static String get msg =>
      tr("Too many failed login attempts. Please try again later.");

  @override
  String toString() => msg;
}
