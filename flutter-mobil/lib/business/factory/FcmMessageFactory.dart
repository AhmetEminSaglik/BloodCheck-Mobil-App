import '../../model/firebase/FcmMessage.dart';

class FcmMessageFactory {
  static FcmMessage createFcmMessage(Map<String, dynamic> json) {
    return FcmMessage.fromJson(json);
  }
}
