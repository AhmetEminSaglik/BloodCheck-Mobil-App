import 'package:bloodcheck/core/i18n/language_switch.dart';
import 'package:bloodcheck/core/i18n/tr.dart';
import 'package:bloodcheck/Pages/afterlogin/homepage/drawer/DrawerCubit.dart';
import 'package:bloodcheck/Pages/afterlogin/homepage/users/patient/HomePagePatient.dart';
import 'package:bloodcheck/Pages/afterlogin/profile/doctor/DoctorProfile.dart';
import 'package:bloodcheck/Pages/afterlogin/profile/patient/PatientProfile.dart';
import 'package:bloodcheck/httprequest/HttpRequestPatient.dart';
import 'package:bloodcheck/model/user/Patient.dart';
import 'package:bloodcheck/util/SafeLogoutDrawerItem.dart';
import 'package:bloodcheck/util/SharedPrefUtils.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:logger/logger.dart';

class PatientDrawer extends StatefulWidget {
  @override
  State<PatientDrawer> createState() => _PatientDrawerState();
  final int patientId;

  const PatientDrawer({super.key, required this.patientId});
}

class _PatientDrawerState extends State<PatientDrawer> {
  static var log = Logger(printer: PrettyPrinter(colors: false));

  static String name = SharedPrefUtils.getName();
  static String lastname = SharedPrefUtils.getLastname();
  late Patient patient;
  late var pageList;
  int selectedIndex = 0;

  @override
  void initState() {
    // TODO: implement initState
    super.initState();
    prepareAll();
  }

  Future<void> prepareAll() async {
    await retrievePatient();
    preparePageList();
  }

  Future<void> retrievePatient() async {
    patient = await HttpRequestPatient.findPatientById(widget.patientId);
  }

  void preparePageList() {
    pageList = [
      HomePagePatient(
          patientId: SharedPrefUtils.getUserId(),
          displayNamePatientPage: "$name $lastname"),
      PatientProfile(patientId: SharedPrefUtils.getUserId()),
      DoctorProfile(doctorId: patient.doctorId),
    ];
  }

  @override
  Widget build(BuildContext context) {
    return Drawer(
      child: ListView(
        padding: EdgeInsets.zero,
        children: [
          const DrawerHeader(child: Text(""/*"Patient Drawer Header"*/)),
          _buildDrawerListTile(
              context: context, title: tr("HomePage"), selectedIndex: 0),
          _buildDrawerListTile(
              context: context, title: tr("Profile"), selectedIndex: 1),
          _buildDrawerListTile(
              context: context, title: tr("My Doctor"), selectedIndex: 2),
          const LanguageDrawerItem(),
          SafeLogoutDrawerItem(),
        ],
      ),
    );
  }

  ListTile _buildDrawerListTile(
      {required BuildContext context,
      required String title,
      required int selectedIndex}) {
    return ListTile(
      title: Text(title),
      onTap: () {
        context.read<DrawerCubit>().updateBody(pageList[selectedIndex]);
        Navigator.pop(context);
      },
    );
  }
}
