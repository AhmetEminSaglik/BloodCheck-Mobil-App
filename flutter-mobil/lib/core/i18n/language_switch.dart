import 'package:bloodcheck/core/i18n/tr.dart';
import 'package:flutter/material.dart';

String _currentFlag() => isTurkish() ? '🇹🇷' : '🇬🇧';

String _currentName() => isTurkish() ? 'Türkçe' : 'English';

/// Dil secim penceresi: iki secenek, secili olanin yaninda tik isareti.
void showLanguagePicker(BuildContext context) {
  showModalBottomSheet(
    context: context,
    builder: (ctx) => SafeArea(
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          _LanguageOption(flag: '🇹🇷', name: 'Türkçe', code: 'tr', ctx: ctx),
          _LanguageOption(flag: '🇬🇧', name: 'English', code: 'en', ctx: ctx),
        ],
      ),
    ),
  );
}

class _LanguageOption extends StatelessWidget {
  final String flag;
  final String name;
  final String code;
  final BuildContext ctx;

  const _LanguageOption(
      {required this.flag, required this.name, required this.code, required this.ctx});

  @override
  Widget build(BuildContext context) {
    final bool selected = (isTurkish() ? 'tr' : 'en') == code;
    return ListTile(
      leading: Text(flag, style: const TextStyle(fontSize: 24)),
      title: Text(name),
      trailing: selected ? const Icon(Icons.check) : null,
      onTap: () {
        Navigator.pop(ctx);
        if (!selected) setAppLanguage(code);
      },
    );
  }
}

/// Giris ekranindaki dil butonu: secili dilin bayragi ve adi gorunur, dokununca secim acilir.
class LanguageSwitchButton extends StatelessWidget {
  const LanguageSwitchButton({super.key});

  @override
  Widget build(BuildContext context) {
    // const kullanildigi icin dil degisimini kendisi dinler; yoksa eski dilin adi ekranda kalir.
    return ValueListenableBuilder<String?>(
      valueListenable: appLanguage,
      builder: (context, _, __) => TextButton(
        onPressed: () => showLanguagePicker(context),
        child: Text('${_currentFlag()}  ${_currentName()}'),
      ),
    );
  }
}

/// Menude (drawer) dil satiri: bayrak + secili dilin adi.
class LanguageDrawerItem extends StatelessWidget {
  const LanguageDrawerItem({super.key});

  @override
  Widget build(BuildContext context) {
    return ValueListenableBuilder<String?>(
      valueListenable: appLanguage,
      builder: (context, _, __) => ListTile(
        leading: Text(_currentFlag(), style: const TextStyle(fontSize: 22)),
        title: Text(_currentName()),
        onTap: () => showLanguagePicker(context),
      ),
    );
  }
}
