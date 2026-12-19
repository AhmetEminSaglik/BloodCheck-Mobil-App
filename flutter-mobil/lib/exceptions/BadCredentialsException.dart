import 'dart:core';

import 'package:bloodcheck/core/i18n/tr.dart';

class BadCredentialsException implements Exception {
  static String get msg => tr("Username or password is incorrect");
}