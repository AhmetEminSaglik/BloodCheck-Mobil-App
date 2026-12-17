class BaseHttpRequestConfig {
  // Adresler build sirasinda --dart-define ile verilir, verilmezse prod adresleri kullanilir.
  // Ornek (emulator + lokal backend): flutter run --dart-define=API_URL=http://10.0.2.2:8081/api/1.0
  // Build komutlari: DEPLOY.md
  static const String _baseUrl = String.fromEnvironment('API_URL',
      defaultValue: 'https://bloodcheck.aesaglik.com/api/1.0');
  static const String remoteFrontendIp = String.fromEnvironment('FRONTEND_URL',
      defaultValue: 'https://bloodcheck.aesaglik.com');
  static const String _apiVersion = "";

  static String get baseUrl => _baseUrl;
  static String get apiVersion => _apiVersion;
}
