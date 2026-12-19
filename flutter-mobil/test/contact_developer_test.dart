import 'package:bloodcheck/core/contact/contact_developer.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  test('mail uri has developer address, app label in subject and %20 for spaces', () {
    final uri = buildContactMailUri('Login problem', 'Hello there');
    expect(uri.scheme, 'mailto');
    expect(uri.path, kDeveloperEmail);
    expect(uri.query, 'subject=BloodCheck%20Mobil%20-%20Login%20problem&body=Hello%20there');
  });
}
