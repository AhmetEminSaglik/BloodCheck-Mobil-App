import 'package:bloodcheck/core/i18n/tr.dart';
import 'package:flutter/material.dart';

/// TR / EN arasinda gecis yapan buton. Giris ekraninda ve menulerde kullanilir.
class LanguageSwitchButton extends StatelessWidget {
  const LanguageSwitchButton({super.key});

  @override
  Widget build(BuildContext context) {
    return TextButton.icon(
      icon: const Icon(Icons.language),
      label: Text(tr('Language: English')),
      onPressed: () => setAppLanguage(isTurkish() ? 'en' : 'tr'),
    );
  }
}

/// Menude (drawer) gosterilen dil secimi.
class LanguageDrawerItem extends StatelessWidget {
  const LanguageDrawerItem({super.key});

  @override
  Widget build(BuildContext context) {
    return ListTile(
      leading: const Icon(Icons.language),
      title: Text(tr('Language: English')),
      onTap: () => setAppLanguage(isTurkish() ? 'en' : 'tr'),
    );
  }
}
