import 'package:bloodcheck/core/i18n/tr.dart';
import 'package:flutter/material.dart';
import 'package:url_launcher/url_launcher.dart';

const String kDeveloperEmail = 'ahmeteminsaglik@gmail.com';
const String kAppLabel = 'BloodCheck Mobil';

/// Telefonun mail uygulamasini alici, konu ve mesaj dolu olarak acar.
/// Backend veya mail sunucusu gerekmez; kullanici sadece Gonder'e basar.
Future<void> sendContactMail(
    BuildContext context, String subject, String body) async {
  final uri = buildContactMailUri(subject, body);
  bool ok;
  try {
    ok = await launchUrl(uri);
  } catch (e) {
    ok = false;
  }
  if (!ok && context.mounted) {
    ScaffoldMessenger.of(context).showSnackBar(SnackBar(
      content: Text(
          tr('No mail app found. Please write to {0}', [kDeveloperEmail])),
    ));
  }
}

Uri buildContactMailUri(String subject, String body) => Uri(
      scheme: 'mailto',
      path: kDeveloperEmail,
      query: _encode({
        'subject': '$kAppLabel - $subject',
        'body': body,
      }),
    );

// Uri.queryParameters bosluklari "+" yapar, mail uygulamalari bunu bozar.
String _encode(Map<String, String> p) => p.entries
    .map((e) =>
        '${Uri.encodeComponent(e.key)}=${Uri.encodeComponent(e.value)}')
    .join('&');

Future<void> showContactDialog(BuildContext context) {
  final subjectCtrl = TextEditingController();
  final bodyCtrl = TextEditingController();
  return showDialog(
    context: context,
    builder: (ctx) => AlertDialog(
      title: Text(tr('Contact the developer')),
      content: Column(mainAxisSize: MainAxisSize.min, children: [
        TextField(
            controller: subjectCtrl,
            decoration: InputDecoration(labelText: tr('Subject'))),
        TextField(
            controller: bodyCtrl,
            maxLines: 5,
            decoration: InputDecoration(labelText: tr('Message'))),
      ]),
      actions: [
        TextButton(
            onPressed: () => Navigator.pop(ctx), child: Text(tr('Cancel'))),
        FilledButton(
          onPressed: () {
            Navigator.pop(ctx);
            sendContactMail(context, subjectCtrl.text.trim(), bodyCtrl.text);
          },
          child: Text(tr('Send')),
        ),
      ],
    ),
  );
}
