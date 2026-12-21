import 'package:bloodcheck/core/i18n/language_switch.dart';
import 'package:bloodcheck/core/i18n/tr.dart';
import 'package:bloodcheck/Pages/afterlogin/datamanipulator/DataManipulatorPage.dart';
import 'package:bloodcheck/Pages/afterlogin/homepage/appbar/AppBarCubit.dart';
import 'package:bloodcheck/Pages/afterlogin/homepage/drawer/DrawerCubit.dart';
import 'package:bloodcheck/Pages/afterlogin/homepage/users/admin/HomePageAdmin.dart';
import 'package:bloodcheck/Pages/afterlogin/profile/admin/AdminProfile.dart';
import 'package:bloodcheck/Pages/afterlogin/signuppage/DoctorSignUpPage.dart';
import 'package:bloodcheck/Pages/afterlogin/signuppage/PatientSignUpPage.dart';
import 'package:bloodcheck/util/SafeLogoutDrawerItem.dart';
import 'package:bloodcheck/util/SharedPrefUtils.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';

class AdminDrawer extends StatefulWidget {
  const AdminDrawer({super.key});

  @override
  State<AdminDrawer> createState() => _AdminDrawerState();
}

class _AdminDrawerState extends State<AdminDrawer> {
  var pageList = [
    const HomePageAdmin(),
    AdminProfile(adminId: SharedPrefUtils.getUserId()),
    const DoctorSignUpPage(),
    const PatientSignUpPage(),
    const DataManipulatorPage(),
  ];
  int selectedIndex = 0;

  /*getData() {
    switch(SharedPref.sp.getInt(EnumUserProp.ROLE_ID)){
      case EnumUserRole.ADMIN.roleId:
      case EnumUserRole.DOCTOR.roleId:

    }*/

  @override
  Widget build(BuildContext context) {
    return Drawer(
      child: ListView(
        padding: EdgeInsets.zero,
        children: [
          const DrawerHeader(child: Text(""/*"Admin Drawer Header"*/)),
          _buildDrawerListTile(
              context: context, title: tr("HomePage"), selectedIndex: 0),
          _buildDrawerListTile(
              context: context, title: tr("Profile"), selectedIndex: 1),
          _buildDrawerListTile(
              context: context, title: tr("Sign Up Doctor"), selectedIndex: 2),
          _buildDrawerListTile(
              context: context, title: tr("Sign Up Patient"), selectedIndex: 3),
          _buildDrawerListTile(
              context: context, title: tr("Data Manipulator"), selectedIndex: 4),
          const LanguageDrawerItem(),
          SafeLogoutDrawerItem(),
        ],
      ),
    );
  }

  ListTile _buildDrawerListTile({
    required BuildContext context,
    required String title,
    required int selectedIndex,
  }) {
    return ListTile(
      title: Text(title),
      onTap: () {
        context.read<DrawerCubit>().updateBody(pageList[selectedIndex]);
        if (selectedIndex != 0) {
          context.read<AppBarCubit>().setTitleRoleName();
        }
        Navigator.pop(context);
      },
    );
  }
}
