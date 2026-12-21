import 'package:flutter/foundation.dart';

class BaseHttpRequestConfig {
  // Oncelik: --dart-define=API_URL verilirse o kullanilir.
  // Verilmezse debug calistirmada emulatordeki lokal backend (10.0.2.2 = bilgisayarin localhost'u),
  // release/bundle'da prod adresi kullanilir. Build komutlari: DEPLOY.md
  static const String _definedApiUrl = String.fromEnvironment('API_URL');
  static const String _localApiUrl = 'http://10.0.2.2:8081/api/1.0';
  static const String _prodApiUrl = 'https://bloodcheck.aesaglik.com/api/1.0';

  static const String remoteFrontendIp = String.fromEnvironment('FRONTEND_URL',
      defaultValue: 'https://bloodcheck.aesaglik.com');
  static const String _apiVersion = "";

  static String get baseUrl {
    if (_definedApiUrl.isNotEmpty) return _definedApiUrl;
    return kDebugMode ? _localApiUrl : _prodApiUrl;
  }

  static String get apiVersion => _apiVersion;
}
