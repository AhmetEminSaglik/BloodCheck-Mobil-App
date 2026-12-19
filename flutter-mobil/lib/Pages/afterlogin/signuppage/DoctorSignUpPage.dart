import 'package:bloodcheck/core/i18n/tr.dart';
import 'dart:convert';

import 'package:bloodcheck/Product/CustomButton.dart';
import 'package:bloodcheck/Product/FormCustomInput.dart';
import 'package:bloodcheck/business/factory/UserFactory.dart';
import 'package:bloodcheck/core/ResponsiveDesign.dart';
import 'package:bloodcheck/httprequest/HttpRequestDoctor.dart';
import 'package:bloodcheck/httprequest/ResponseEntity.dart';
import 'package:bloodcheck/model/user/Doctor.dart';
import 'package:bloodcheck/model/user/User.dart';
import 'package:bloodcheck/model/userrole/EnumUserRole.dart';
import 'package:bloodcheck/util/CustomAlertDialog.dart';
import 'package:bloodcheck/util/ProductColor.dart';
import 'package:flutter/material.dart';


class DoctorSignUpPage extends StatefulWidget {
  const DoctorSignUpPage({Key? key}) : super(key: key);

  @override
  State<DoctorSignUpPage> createState() => _DoctorSignUpPageState();
}

class _DoctorSignUpPageState extends State<DoctorSignUpPage> {
  var formKey = GlobalKey<FormState>();
  TextEditingController tfUsername = TextEditingController();
  TextEditingController tfPassword = TextEditingController();
  TextEditingController tfName = TextEditingController();
  TextEditingController tfLastname = TextEditingController();
  TextEditingController tfSpecialization = TextEditingController();
  TextEditingController tfGraduate = TextEditingController();

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: ProductColor.bodyBackground,
      body: Padding(
        padding: EdgeInsets.only(
            left: ResponsiveDesign.getScreenWidth() / 25,
            right: ResponsiveDesign.getScreenWidth() / 25,
            top: ResponsiveDesign.getScreenWidth() / 10,
            bottom: ResponsiveDesign.getScreenWidth() / 20),
        child: SingleChildScrollView(
          child: Column(
            children: [
              Form(
                key: formKey,
                child: Column(
                  children: [
                    FormInputTextField(
                        hintText: tr("Username"),
                        controller: tfUsername,
                        obscure: false,
                        compulsoryArea: true),
                    FormInputTextField(
                        hintText: tr("Password"),
                        controller: tfPassword,
                        obscure: true,
                        compulsoryArea: true),
                    FormInputTextField(
                      hintText: tr("Name"),
                      controller: tfName,
                      obscure: false,
                    ),
                    FormInputTextField(
                        hintText: tr("Lastname"),
                        controller: tfLastname,
                        obscure: false),
                    FormInputTextField(
                        hintText: tr("Specialization"),
                        controller: tfSpecialization,
                        obscure: false,
                        compulsoryArea: false),
                    FormInputTextField(
                        hintText: tr("Graduate"),
                        controller: tfGraduate,
                        obscure: false,
                        compulsoryArea: false),
                    _SignUpButton(
                      formKey: formKey,
                      tfUsername: tfUsername,
                      tfPassword: tfPassword,
                      tfName: tfName,
                      tfLastname: tfLastname,
                      tfSpecialization: tfSpecialization,
                      tfGraduate: tfGraduate,
                    )
                  ],
                ),
              )
            ],
          ),
        ),
      ),
    );
  }
}

class _SignUpButton extends StatelessWidget {
  final TextEditingController tfUsername,
      tfPassword,
      tfName,
      tfLastname,
      tfSpecialization,
      tfGraduate;
  GlobalKey<FormState> formKey;

  _SignUpButton(
      {required this.formKey,
      required this.tfUsername,
      required this.tfPassword,
      required this.tfName,
      required this.tfLastname,
      required this.tfSpecialization,
      required this.tfGraduate}); //({super.key /*,required this.screenInfo*/});

  @override
  Widget build(BuildContext context) {
    return SizedBox(
        width: ResponsiveDesign.getScreenWidth() / 1.5,
        height: ResponsiveDesign.getScreenHeight() / 15,
        child: CustomButton(
            action: () {
              _signUpProcess(context);
            },
            text: tr("Sign Up"),
            textColor: ProductColor.white,
            backgroundColor: ProductColor.pink));
  }

  void resetTextFields(List<TextEditingController> list) {
    list.forEach((e) => e.text = "");
  }

  void _signUpProcess(BuildContext context) async {
    bool controlResult = formKey.currentState!.validate();
    if (controlResult) {
      String username = tfUsername.text;
      String pass = tfPassword.text;
      String name = tfName.text;
      String lastname = tfLastname.text;
      String specialization = tfSpecialization.text;
      String graduate = tfGraduate.text;
      var request = HttpRequestDoctor();
      Doctor doctor = Doctor(
          id: 0,
          roleId: EnumUserRole.DOCTOR.roleId,
          name: name,
          lastname: lastname,
          username: username,
          password: pass,
          specialization: specialization,
          graduate: graduate);
      request.signUp(doctor).then((resp) async {
        Map<String, dynamic> jsonData = json.decode(resp.body);

        var respEntity = ResponseEntity.fromJson(jsonData);
        if (!respEntity.success) {
          showAlertDialogInvalidUsername(
              context: context, msg: respEntity.message);
        } else {
          User user = UserFactory.createUser(respEntity.data);
          showAlertDialogDoctorSignUpSuccessfully(
              context: context, msg: respEntity.message);
          List<TextEditingController> list = [
            tfUsername,
            tfPassword,
            tfName,
            tfLastname
          ];
          resetTextFields(list);
        }
      });
    }
  }

  void showAlertDialogInvalidUsername(
      {required BuildContext context, required String msg}) {
    showDialog(
        context: context,
        builder: (builder) => CustomAlertDialog.getAlertDialogUserSignUp(
            success: false,
            context: context,
            title: tr("Sign-Up"),
            subTitle: tr("Failed :"),
            msg: msg,
            roleId: EnumUserRole.DOCTOR.roleId));
  }

  void showAlertDialogDoctorSignUpSuccessfully(
      {required BuildContext context, required String msg}) {
    showDialog(
        context: context,
        builder: (builder) => CustomAlertDialog.getAlertDialogUserSignUp(
            success: true,
            context: context,
            title: tr("Sign-Up"),
            subTitle: tr("Successfull"),
            msg: msg,
            roleId: EnumUserRole.DOCTOR.roleId));
  }
}
