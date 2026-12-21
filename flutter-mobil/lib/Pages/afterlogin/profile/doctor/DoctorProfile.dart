import 'package:bloodcheck/core/i18n/tr.dart';
import 'package:bloodcheck/Pages/afterlogin/profile/ProfilUpdatedCubit.dart';
import 'package:bloodcheck/Product/CustomButton.dart';
import 'package:bloodcheck/Product/CustomText.dart';
import 'package:bloodcheck/core/ResponsiveDesign.dart';
import 'package:bloodcheck/httprequest/HttpRequestDoctor.dart';
import 'package:bloodcheck/model/user/Doctor.dart';
import 'package:bloodcheck/util/PermissionUtils.dart';
import 'package:bloodcheck/util/ProductColor.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';

import 'DoctorUpdateProfilePage.dart';

class DoctorProfile extends StatefulWidget {
  int doctorId;

  DoctorProfile({super.key, required this.doctorId});

  @override
  State<DoctorProfile> createState() => _DoctorProfileState();
}

class _DoctorProfileState extends State<DoctorProfile> {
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
            builder: (context) => DoctorUpdateProfilePage(doctor: doctor)));
  }

  @override
  Widget build(BuildContext context) {
    retrieveData();
    return Scaffold(
      // resizeToAvoidBottomInset: true,
      backgroundColor: ProductColor.bodyBackground,
      body: isLoading
          ? const Center(child: CircularProgressIndicator())
          : SingleChildScrollView(
            child: Padding(
                padding: EdgeInsets.only(
                  left: ResponsiveDesign.getScreenWidth() / 20,
                  right: ResponsiveDesign.getCertainWidth() / 20,
                  top: ResponsiveDesign.getScreenHeight() / 40,
                ),
                child: Column(
                  children: [
                    renderPage(),
                    PermissionUtils.letRunForDoctor()
                        ? Text(
                            tr("My Profile"),
                            style: TextStyle(
                              fontSize: ResponsiveDesign.getScreenHeight() / 30,
                              color: ProductColor.black,
                            ),
                          )
                        : Container(),
                    _getProfileTitleForDoctor(),
                    SizedBox(height: spaceHeight),
                    PermissionUtils.letRunForDoctor()
                        ? CustomTextWithSizeBox(
                            space: spaceHeight,
                            text1: tr("Username"),
                            text2: doctor.username.isNotEmpty
                                ? doctor.username
                                : unknowData,
                          )
                        : Container(),
                    CustomTextWithSizeBox(
                        space: spaceHeight,
                        text1: tr("Name"),
                        text2: doctor.name.isNotEmpty ? doctor.name : unknowData),
                    CustomTextWithSizeBox(
                      space: spaceHeight,
                      text1: tr("Lastname"),
                      text2: doctor.lastname.isNotEmpty
                          ? doctor.lastname
                          : unknowData,
                    ),
                    CustomTextWithSizeBox(
                        space: spaceHeight,
                        text1: tr("Specialization"),
                        text2: doctor.specialization),
                    CustomTextWithSizeBox(
                        space: spaceHeight,
                        text1: tr("Graduate"),
                        text2: doctor.graduate),
                    _getUpdateProfileButtonForDoctor(),
                  ],
                ),
              ),
          ),
    );
  }

  Widget _getProfileTitleForDoctor() {
    if (PermissionUtils.letRunForPatient()) {
      return Text(
        tr("My Doctor Profile"),
        style: TextStyle(
          fontSize: ResponsiveDesign.getScreenHeight() / 30,
          color: ProductColor.black,
        ),
      );
    }
    return Container();
  }

  Widget _getUpdateProfileButtonForDoctor() {
    if (PermissionUtils.letRunForDoctor()) {
      return CustomButton(
        action: () {
          updateProfile();
        },
        text: tr("Update Profile"),
      );
    }
    return Container();
  }

  Future<void> retrieveData() async {
    if (isLoading) {
      doctor = await HttpRequestDoctor.findById(widget.doctorId);
      setState(() {
        isLoading = false;
      });
    }
  }
}

class CustomTextWithSizeBox extends StatelessWidget {
  String text1 = "";
  String text2 = "";
  final double space;

  CustomTextWithSizeBox({super.key, text1, text2, required this.space}) {
    text1 != null ? this.text1 = text1 : null;
    text2 != null ? this.text2 = text2 : null;
  }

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
