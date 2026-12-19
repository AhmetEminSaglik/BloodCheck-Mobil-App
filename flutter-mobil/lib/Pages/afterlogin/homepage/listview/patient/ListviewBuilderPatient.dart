import 'package:bloodcheck/core/i18n/tr.dart';
import 'package:bloodcheck/Pages/afterlogin/homepage/users/patient/HomePagePatient.dart';
import 'package:bloodcheck/core/ResponsiveDesign.dart';
import 'package:bloodcheck/httprequest/HttpRequestDoctor.dart';
import 'package:bloodcheck/httprequest/HttpRequestPatient.dart';
import 'package:bloodcheck/model/enums/diabetic/EnumDiabeticType.dart';
import 'package:bloodcheck/model/user/Patient.dart';
import 'package:bloodcheck/util/IndexColorUtil.dart';
import 'package:bloodcheck/util/ProductColor.dart';
import 'package:flutter/material.dart';

class ListviewBuilderPatient extends StatefulWidget {
  int doctorId;

  ListviewBuilderPatient([this.doctorId = -1]);

  @override
  State<ListviewBuilderPatient> createState() => _ListviewBuilderPatientState();
}

class _ListviewBuilderPatientState extends State<ListviewBuilderPatient> {
  bool isLoading = true;
  List<Patient> patientList = [];

  @override
  void initState() {
    super.initState();
    retrivePatientList();
  }

  Future<void> retrivePatientList() async {
    isLoading = true;
    setState(() {});
    List<Patient> resp;
    try {
      if (widget.doctorId == -1) {
        resp = await HttpRequestPatient.getPatientList();
      } else {
        resp = await HttpRequestDoctor.getPatientListOfDoctorId(widget.doctorId);
      }
    } catch (e) {
      // Hata durumunda sonsuz yukleme yerine bos liste mesaji gosterilir
      resp = [];
    }
    if (!mounted) return;
    setState(() {
      isLoading = false;
      patientList = resp;
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
        backgroundColor: ProductColor.bodyBackground,
        body: RefreshIndicator(
          onRefresh: () => retrivePatientList(),
          child: isLoading
              ? Center(child: CircularProgressIndicator())
              : getBodyForPatientListView(patientList),
        ));
  }
}

Widget getBodyForPatientListView(List<Patient> patientList) {
  if (patientList.isEmpty) {
    // ListView: bos listede de asagi cekip yenileme calissin
    return ListView(physics: const AlwaysScrollableScrollPhysics(), children: [
      Padding(
      padding: EdgeInsets.only(
          right: ResponsiveDesign.getScreenWidth() / 25,
          top: ResponsiveDesign.getScreenWidth() / 15,
          left: ResponsiveDesign.getScreenWidth() / 25),
      child: Text(
        tr("No patient yet. Pull down to refresh."),
        style: TextStyle(
          fontSize: ResponsiveDesign.getScreenWidth() / 20,
        ),
      ),
    ),
    ]);
  } else {
    return Padding(
      padding: EdgeInsets.only(
        left: ResponsiveDesign.getScreenWidth() / 40,
        top: ResponsiveDesign.getScreenWidth() / 80,
        right: ResponsiveDesign.getScreenWidth() / 40,
      ),
      child: ListView.builder(
          physics: const AlwaysScrollableScrollPhysics(),
          itemCount: patientList.length,
          itemBuilder: (context, index) {
            return InkWell(
              onTap: () {
                navigateToPatientChartPage(
                    context: context,
                    routePage: HomePagePatient(
                        patientId: patientList[index].id,
                        displayNamePatientPage:
                            "${patientList[index].name} ${patientList[index].lastname}"));
              },
              child: Card(
                color: ListViewUtilItemColor.getBackgroundColor(index: index),
                shape: const RoundedRectangleBorder(
                    borderRadius: BorderRadius.all(Radius.circular(15))
                    /*borderRadius: BorderRadius.only(
                          topLeft: Radius.circular(15),
                          bottomRight: Radius.circular(15)),*/
                    ),
                child: Container(
                  height: ResponsiveDesign.getScreenHeight() / 11,
                  child: SingleChildScrollView(
                    child: Padding(
                      padding: EdgeInsets.only(
                        left: ResponsiveDesign.getScreenWidth() / 25,
                        top: ResponsiveDesign.getScreenWidth() / 17,
                        right: ResponsiveDesign.getScreenWidth() / 25,
                      ),
                      child: Row(
                        // mainAxisAlignment: MainAxisAlignment.spaceBetween,
                        children: [
                          ListViewItemText(
                              isBold: false,
                              text:
                                  "${"${patientList[index].name} ${patientList[index].lastname}"}"),
                          const Spacer(),
                          SizedBox(
                              width: ResponsiveDesign.getScreenWidth() / 3.5,
                              child: ListViewItemText(
                                  isBold: true,
                                  text: EnumDiabeticType.getTypeName(
                                      patientList[index].diabeticTypeId))),
                        ],
                      ),
                    ),
                  ),
                ),
              ),
            );
          }),
    );
  }
}

class ListViewItemText extends StatelessWidget {
  const ListViewItemText({super.key, required this.text, required this.isBold});

  final bool isBold;
  final String text;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: EdgeInsets.only(left: ResponsiveDesign.getScreenWidth() / 35),
      child: Text(
        text,
        style: TextStyle(
          fontSize: ResponsiveDesign.getScreenHeight() / 50,
          // isBold
          //     ? ResponsiveDesign.getScreenHeight() / 50
          //     : ResponsiveDesign.getScreenHeight() / 47,
          fontWeight: isBold ? FontWeight.bold : null,
        ),
      ),
    );
  }
}

void navigateToPatientChartPage(
    {required BuildContext context, required routePage}) {
  Navigator.push(context, MaterialPageRoute(builder: (context) => routePage));
}
