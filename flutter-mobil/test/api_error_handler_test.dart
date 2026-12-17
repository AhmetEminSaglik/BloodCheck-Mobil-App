import 'package:bloodcheck/util/ApiErrorHandler.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  http.Response resp(int code) => http.Response('{}', code);

  test('basarili ve 400 yanitlari cagirana birakilir', () {
    expect(() => ApiErrorHandler.check(resp(200)), returnsNormally);
    expect(() => ApiErrorHandler.check(resp(201)), returnsNormally);
    expect(() => ApiErrorHandler.check(resp(400)), returnsNormally);
  });

  test('403, 429 ve 5xx ApiException firlatir', () {
    for (final code in [403, 429, 500, 503]) {
      expect(
          () => ApiErrorHandler.check(resp(code)),
          throwsA(isA<ApiException>()
              .having((e) => e.statusCode, 'statusCode', code)
              .having((e) => e.message, 'message', ApiErrorHandler.messageFor(code))));
    }
  });

  test('oturum yokken 401 sadece ApiException firlatir', () {
    expect(
        () => ApiErrorHandler.check(resp(401)),
        throwsA(isA<ApiException>()
            .having((e) => e.message, 'message', ApiErrorHandler.sessionExpiredMessage)));
  });
}
