import 'package:bloodcheck/httprequest/HttpRequestFirebase.dart';
import 'package:bloodcheck/model/enums/user/EnumUserProp.dart';
import 'package:bloodcheck/model/firebase/FcmToken.dart';
import 'package:bloodcheck/model/user/User.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'FcmTokenUtils.dart';

class SharedPrefUtils {
  static var _sp = null;

  // JWT token sifreli olarak secure storage'da tutulur, HTTP header'lari senkron okuyabilsin diye bellekte de saklanir.
  static const FlutterSecureStorage _secureStorage = FlutterSecureStorage();
  static String _token = "";

  static Future<void> setLoginDataUser(User user) async {
    await initiliazeSharedPref();
    _addDataToSP(user);
  }

  static Future<void> initiliazeSharedPref() async {
    if (_sp != null) return;
    _sp = await SharedPreferences.getInstance();
    // Eski surumlerden kalan sifre ve duz token kayitlarini temizle.
    _sp.remove(EnumUserProp.PASSWORD.name);
    _sp.remove(EnumUserProp.TOKEN.name);
    // Token sadece ilk acilista storage'dan okunur, sonrasinda bellekteki deger esastir.
    _token = await _secureStorage.read(key: EnumUserProp.TOKEN.name) ?? "";
  }

  static bool hasSession() {
    return getUserId() != -1 && _token.isNotEmpty;
  }

  static Future<void> clearSession() async {
    _token = "";
    await _secureStorage.delete(key: EnumUserProp.TOKEN.name);
    await _sp.clear();
  }

  static void _addDataToSP(User user) {
    _sp.setInt(EnumUserProp.ID.name, user.id);
    _sp.setInt(EnumUserProp.ROLE_ID.name, user.roleId);
    _sp.setString(EnumUserProp.USERNAME.name, user.username);
    _sp.setString(EnumUserProp.NAME.name, user.name);
    _sp.setString(EnumUserProp.LASTNAME.name, user.lastname);
    // _sp.setString(EnumUserProp.TOKEN.name, user.token);

    if (user.token?.isNotEmpty ?? false) {
      updateToken(user.token);
    }

    saveFcmToken();
  }

  static void saveFcmToken() {
    FcmToken fcmToken = FcmToken(
        userId: SharedPrefUtils.getUserId(), token: FcmTokenUtils.getToken());
    HttpRequestFirebase.saveFcmToken(fcmToken);
  }

  static void deleteFcmToken() {
    FcmToken fcmToken = FcmToken(
        userId: SharedPrefUtils.getUserId(), token: FcmTokenUtils.getToken());
    HttpRequestFirebase.deleteToken(fcmToken);
  }

  static int getRoleId() {
    var value = _sp.getInt(EnumUserProp.ROLE_ID.name);
    return value ?? -1;
    return _sp.getInt(EnumUserProp.ROLE_ID.name);
  }

  static int getUserId() {
    var value = _sp.getInt(EnumUserProp.ID.name);
    return value ?? -1;
    // return _sp.getInt(EnumUserProp.ID.name);
  }

  static String getUsername() {
    var value = _sp.getString(EnumUserProp.USERNAME.name);
    return value ?? "";
  }

  static String getName() {
    var value = _sp.getString(EnumUserProp.NAME.name);
    return value ?? "";
    // return _sp.getString(EnumUserProp.NAME.name);
  }

  static String getLastname() {
    var value = _sp.getString(EnumUserProp.LASTNAME.name);
    return value ?? "";
    // return _sp.getString(EnumUserProp.LASTNAME.name);
  }

  static String getToken() {
    return _token;
  }

  static void updateToken(String token) {
    _token = token;
    _secureStorage.write(key: EnumUserProp.TOKEN.name, value: token);
  }

  // static void clearToken() {
  //   updateToken("");
  // }

  static get sp => _sp;
}
