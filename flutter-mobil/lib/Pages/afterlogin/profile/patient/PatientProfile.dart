import 'package:bloodcheck/core/i18n/tr.dart';
import 'package:bloodcheck/Pages/afterlogin/profile/ProfilUpdatedCubit.dart';
import 'package:bloodcheck/Product/CustomButton.dart';
import 'package:bloodcheck/Product/CustomText.dart';
import 'package:bloodcheck/core/ResponsiveDesign.dart';
import 'package:bloodcheck/httprequest/HttpRequestPatient.dart';
import 'package:bloodcheck/model/enums/diabetic/EnumDiabeticType.dart';
import 'package:bloodcheck/model/user/Doctor.dart';
import 'package:bloodcheck/model/user/Patient.dart';
import 'package:bloodcheck/util/ProductColor.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';

import 'PatientUpdateProfilePage.dart';

class PatientProfile extends StatefulWidget {
  int patientId;

  PatientProfile({super.key, required this.patientId});

  @override
  State<PatientProfile> createState() => _PatientProfileState();
}

class _PatientProfileState extends State<PatientProfile> {
  late Patient patient;
  late Doctor doctor;
  bool isLoading = true;
  final String unknowData = tr("Unknown Data");
  final double spaceHeight = ResponsiveDesign.getScreenHeight() / 40;

  BlocBuilder<ProfilUpdatedCubit, bool> renderPage() {
    return BlocBuilder<ProfilUpdatedCubit, bool>(
      builder: (builder, isUpdated) {
        if (isUpdated) {
          isLoading = isUpdated;
          retrieveData();
          context.read<ProfilUpdatedCubit>().setFalse();
        }
        return Container();
      },
    );
  }

  void updateProfile() {
    Navigator.push(
        context,
        MaterialPageRoute(
            builder: (context) => PatientUpdateProfilePage(
                  patient: patient,
                )));
  }

  @override
  Widget build(BuildContext context) {
    retrieveData();
    return Scaffold(
      backgroundColor: ProductColor.bodyBackground,
      body: SingleChildScrollView(
        child: isLoading
            ? const Center(child: CircularProgressIndicator())
            : Padding(
                padding: EdgeInsets.only(
                  left: ResponsiveDesign.getScreenWidth() / 20,
                  right: ResponsiveDesign.getCertainWidth() / 20,
                  top: ResponsiveDesign.getScreenHeight() / 40,
                ),
                child: Column(
                  children: [
                    renderPage(),
                    Padding(
                      padding: EdgeInsets.only(
                          bottom: ResponsiveDesign.getScreenHeight() / 25),
                      child: Column(children: [
                        Text(
                          tr("My Profile"),
                          style: TextStyle(
                            fontSize: ResponsiveDesign.getScreenHeight() / 30,
                            color: ProductColor.black,
                          ),
                        ),
                        SizedBox(height: spaceHeight),
                        CustomTextWithSizeBox(
                            space: spaceHeight,
                            text1: tr("Username"),
                            text2: patient.username.isNotEmpty
                                ? patient.username
                                : unknowData),
                        CustomTextWithSizeBox(
                            space: spaceHeight,
                            text1: tr("Name"),
                            text2: patient.name.isNotEmpty
                                ? patient.name
                                : unknowData),
                        CustomTextWithSizeBox(
                          space: spaceHeight,
                          text1: tr("Lastname"),
                          text2: patient.lastname.isNotEmpty
                              ? patient.lastname
                              : unknowData,
                        ),
                        CustomTextWithSizeBox(
                            space: spaceHeight,
                            text1: tr("Doctor"),
                            text2: doctor.lastname),
                        CustomTextWithSizeBox(
                            space: spaceHeight,
                            text1: tr("Diabetic Type"),
                            text2: EnumDiabeticType.getTypeName(
                                patient.diabeticTypeId)),
                      ]),
                    ),
                    CustomButton(text: tr("Update Profile"), action: updateProfile),
                  ],
                ),
              ),
      ),
    );
  }

  Future<void> retrieveData() async {
    if (isLoading) {
      patient = await HttpRequestPatient.findPatientById(widget.patientId);
      doctor =
          await HttpRequestPatient.findResponsibleDoctorByPatientId(patient.id);
      setState(() {
        isLoading = false;
      });
    }
  }
}

class CustomTextWithSizeBox extends StatelessWidget {
  final String text1;
  final String text2;
  final double space;

  const CustomTextWithSizeBox(
      {super.key, required this.text1, required this.text2, required this.space});

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        CustomText(text1: text1, text2: text2),
        SizedBox(
          height: space,
        )
      ],
    );
  }
}
