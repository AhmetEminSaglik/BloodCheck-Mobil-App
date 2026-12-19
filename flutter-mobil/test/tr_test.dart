import 'package:bloodcheck/core/i18n/tr.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  tearDown(() => debugLanguageOverride = null);

  test('Turkce telefonda Turkce metin doner', () {
    debugLanguageOverride = 'tr';
    expect(tr('Login'), 'Giriş');
    expect(tr('Please enter {0}', ['x']), 'Lütfen x girin');
  });

  test('Diger dillerde Ingilizce metin doner', () {
    debugLanguageOverride = 'en';
    expect(tr('Login'), 'Login');
    expect(tr('Please enter {0}', ['x']), 'Please enter x');
  });

  test('Cevirisi olmayan metin oldugu gibi kalir', () {
    debugLanguageOverride = 'tr';
    expect(tr('Unknown text'), 'Unknown text');
  });
}
