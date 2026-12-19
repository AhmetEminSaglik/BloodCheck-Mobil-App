import 'package:bloodcheck/core/i18n/tr.dart';
import 'package:bloodcheck/Pages/afterlogin/homepage/listview/doctor/ListviewBuilderDoctor.dart';
import 'package:bloodcheck/Pages/afterlogin/homepage/listview/patient/ListviewBuilderPatient.dart';
import 'package:flutter/material.dart';
import 'package:font_awesome_flutter/font_awesome_flutter.dart';

class HomePageAdmin extends StatefulWidget {
  const HomePageAdmin({Key? key}) : super(key: key);

  @override
  State<HomePageAdmin> createState() => _HomePageAdminState();
}

class _HomePageAdminState extends State<HomePageAdmin> {
  var pageList = [ListviewBuilderDoctor(), ListviewBuilderPatient()];
  int selectedIndex = 0;
  var cont = PageController();

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: IndexedStack(
        index: selectedIndex,
        children: pageList,
      ),
      bottomNavigationBar: BottomNavigationBar(
        items: [
          BottomNavigationBarItem(
              icon: const FaIcon(FontAwesomeIcons.userDoctor), label: tr("Doctor")),
          BottomNavigationBarItem(
              icon: const FaIcon(FontAwesomeIcons.bed), label: tr("Patient")),
        ],
        currentIndex: selectedIndex,
        onTap: (index) {
          setState(() {
            selectedIndex = index;
          });
        },
      ),
    );
  }
}
