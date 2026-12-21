import 'dart:ui';

import 'package:flutter/foundation.dart';
import 'package:shared_preferences/shared_preferences.dart';

/// Basit dil destegi: telefonun dili Turkce ise Turkce, degilse Ingilizce metin gosterilir.
/// Anahtar Ingilizce metnin kendisidir; Turkcesi yoksa Ingilizce kalir.
/// Degisken iceren metinlerde {0}, {1} ... kullanilir: tr("Please enter {0}", [hint]).
String tr(String text, [List<Object?> args = const []]) {
  String result = isTurkish() ? (_turkish[text] ?? text) : text;
  for (int i = 0; i < args.length; i++) {
    result = result.replaceAll('{$i}', '${args[i]}');
  }
  return result;
}

/// Testlerde dili sabitlemek icin; null ise telefonun dili kullanilir.
String? debugLanguageOverride;

/// Kullanicinin uygulama icinden sectigi dil ('tr' / 'en'); null ise telefonun dili kullanilir.
final ValueNotifier<String?> appLanguage = ValueNotifier<String?>(null);

const String _languagePrefKey = 'app_language';

bool isTurkish() {
  final String lang = debugLanguageOverride ??
      appLanguage.value ??
      PlatformDispatcher.instance.locale.languageCode;
  return lang == 'tr';
}

/// Uygulama acilirken kayitli dil secimini yukler.
Future<void> loadAppLanguage() async {
  final SharedPreferences sp = await SharedPreferences.getInstance();
  appLanguage.value = sp.getString(_languagePrefKey);
}

/// Dili degistirir ve secimi kaydeder; ekranlar yeni dille yeniden cizilir.
Future<void> setAppLanguage(String languageCode) async {
  final SharedPreferences sp = await SharedPreferences.getInstance();
  await sp.setString(_languagePrefKey, languageCode);
  appLanguage.value = languageCode;
}

const Map<String, String> _turkish = {
  // Login
  'Login': 'Giriş',
  'Username': 'Kullanıcı adı',
  'Password': 'Şifre',
  'Please enter {0}': 'Lütfen {0} girin',
  'Please enter {0} or more character': 'Lütfen en az {0} karakter girin',
  'Please enter {0} or less character': 'Lütfen en fazla {0} karakter girin',
  'How to Login?': 'Nasıl giriş yapılır?',
  'Demo app: data is sample data and is reset regularly.': 'Demo uygulama: veriler örnektir ve düzenli olarak sıfırlanır.',
  'Could not connect to server. Server could be down.': 'Sunucuya bağlanılamadı. Sunucu kapalı olabilir.',
  'Timeout: Unable to reach the server.': 'Zaman aşımı: Sunucuya ulaşılamadı.',
  'Username or password is incorrect': 'Kullanıcı adı veya şifre hatalı',
  'Too many failed login attempts. Please try again later.': 'Çok fazla hatalı giriş denemesi. Lütfen daha sonra tekrar deneyin.',
  'username: doctor1\npassword: pass\nor\nusername: patient1\npassword: pass\n\n5 Doctor and 20 patients\nare saved for demo.\n\nYou can switch number\nfor doctor 1-5,\nfor patient 1-20.\n\nHopes you having fun.':
      'kullanıcı adı: doctor1\nşifre: pass\nveya\nkullanıcı adı: patient1\nşifre: pass\n\nDemo için 5 doktor ve\n20 hasta kayıtlı.\n\nNumarayı değiştirebilirsiniz:\ndoktor için 1-5,\nhasta için 1-20.\n\nİyi eğlenceler.',
  // Gelistiriciyle iletisim
  'Contact the developer': 'Geliştiriciyle iletişim',
  'Subject': 'Konu',
  'Message': 'Mesaj',
  'Cancel': 'Vazgeç',
  'Send': 'Gönder',
  'No mail app found. Please write to {0}': 'Mail uygulaması bulunamadı, lütfen {0} adresine yazın.',
  // Hata mesajlari
  'Your session has expired. Please log in again.': 'Oturumunuzun süresi doldu. Lütfen tekrar giriş yapın.',
  'You are not allowed to do this.': 'Bu işlem için yetkiniz yok.',
  'Too many requests. Please try again later.': 'Çok fazla istek. Lütfen daha sonra tekrar deneyin.',
  'Server error. Please try again later.': 'Sunucu hatası. Lütfen daha sonra tekrar deneyin.',
  'Database is being reset. Please try again in a moment.': 'Veritabanı sıfırlanıyor. Lütfen biraz sonra tekrar deneyin.',
  // Roller ve menu
  'Admin': 'Admin',
  'Doctor': 'Doktor',
  'Patient': 'Hasta',
  'HomePage': 'Ana Sayfa',
  '{0} Page': '{0} Sayfası',
  'Profile': 'Profil',
  'My Doctor': 'Doktorum',
  'Sign Up Doctor': 'Doktor Kaydı',
  'Sign Up Patient': 'Hasta Kaydı',
  'Data Manipulator': 'Veri Yönetimi',
  'Safe Logout': 'Güvenli Çıkış',
  'My Disease Chart': 'Hastalık Grafiğim',
  // Listeler
  'No doctor found. Pull down to refresh.': 'Doktor bulunamadı. Yenilemek için aşağı çekin.',
  'No patient yet. Pull down to refresh.': 'Henüz hasta yok. Yenilemek için aşağı çekin.',
  // Hasta sayfasi / grafik
  'Daily': 'Günlük',
  'Weekly': 'Haftalık',
  'Monthly': 'Aylık',
  'Blood Sugar': 'Kan Şekeri',
  'Blood Pressure': 'Tansiyon',
  'Calcium': 'Kalsiyum',
  'Magnesium': 'Magnezyum',
  'Activated QR': 'Aktif QR',
  'Activated QR : {0}': 'Aktif QR : {0}',
  'Set Patient Timer': 'Sensör Süresini Ayarla',
  'Setup Patient Timer': 'Sensör Süresini Ayarla',
  'Detail LineChart': 'Detaylı Grafik',
  'No measurement yet. Pull down to refresh.': 'Henüz ölçüm yok. Yenilemek için aşağı çekin.',
  'Patient Timer setup is cancelled': 'Sensör süresi ayarı iptal edildi',
  'Timer is updated Successfully.': 'Sensör süresi güncellendi.',
  'FAILED :\n{0}': 'BAŞARISIZ :\n{0}',
  'Next Time : {0}': 'Sonraki ölçüm : {0}',
  'Not found record Blood Result': 'Kan sonucu kaydı bulunamadı',
  'Sensor Timer : {0}': 'Sensör süresi : {0}',
  'Please Wait': 'Lütfen bekleyin',
  'Data Is Not Found': 'Veri bulunamadı',
  'Not Implemented Yet': 'Henüz eklenmedi',
  'Timer can be setup minimum 1 minute.': 'Süre en az 1 dakika olabilir.',
  // Profil
  'My Profile': 'Profilim',
  'My Doctor Profile': 'Doktorumun Profili',
  'Name': 'Ad',
  'Lastname': 'Soyad',
  'Specialization': 'Uzmanlık',
  'Graduate': 'Mezuniyet',
  'Diabetic Type': 'Diyabet Tipi',
  'Unknown Data': 'Bilinmeyen veri',
  'Update Profile': 'Profili Güncelle',
  'Update': 'Güncelle',
  'Updated Successfuly': 'Başarıyla güncellendi',
  'Must be filled at least one area to update profile': 'Profili güncellemek için en az bir alan doldurulmalı',
  // Kayit
  'Sign Up': 'Kayıt Ol',
  'Sign-Up': 'Kayıt',
  'Failed :': 'Başarısız :',
  'Successfull': 'Başarılı',
  'Select Doctor': 'Doktor seçin',
  'Select Diabetic Type': 'Diyabet tipi seçin',
  'Doctor Validation': 'Doktor Onayı',
  'Diabetic Type Validation': 'Diyabet Tipi Onayı',
  'Are you sure you want to select': 'Seçmek istediğinize emin misiniz',
  // Admin veri yonetimi
  'Reset All Data': 'Tüm Verileri Sıfırla',
  'Reset All Data : {0}': 'Tüm Verileri Sıfırla : {0}',
  'Go To Web Url': 'Web Sitesine Git',
  'Go To Delete Account Page': 'Hesap Silme Sayfasına Git',
};
