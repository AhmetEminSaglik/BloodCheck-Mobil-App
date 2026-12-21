import 'package:bloodcheck/core/i18n/tr.dart';
import 'package:bloodcheck/Pages/afterlogin/profile/ProfilUpdatedCubit.dart';
import 'package:bloodcheck/Product/CustomButton.dart';
import 'package:bloodcheck/Product/FormCustomInput.dart';
import 'package:bloodcheck/core/ResponsiveDesign.dart';
import 'package:bloodcheck/httprequest/HttpRequestAdmin.dart';
import 'package:bloodcheck/httprequest/ResponseEntity.dart';
import 'package:bloodcheck/model/user/Admin.dart';
import 'package:bloodcheck/util/AppBarUtil.dart';
import 'package:bloodcheck/util/CustomSnackBar.dart';
import 'package:bloodcheck/util/ProductColor.dart';
import 'package:bloodcheck/util/SharedPrefUtils.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';

import 'AdminProfile.dart';

class AdminUpdateProfilePage extends StatefulWidget {
  late Admin admin;

  AdminUpdateProfilePage({super.key, required this.admin});

  @override
  State<AdminUpdateProfilePage> createState() => _AdminUpdateProfilePageState();
}

class _AdminUpdateProfilePageState extends State<AdminUpdateProfilePage> {
  var formKey = GlobalKey<FormState>();
  TextEditingController tfUsername = TextEditingController();
  TextEditingController tfPassword = TextEditingController();
  TextEditingController tfName = TextEditingController();
  TextEditingController tfLastname = TextEditingController();

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBarUtil.getAppBar(),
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
                      compulsoryArea: false,
                    ),
                    FormInputTextField(
                      hintText: tr("Password"),
                      controller: tfPassword,
                      obscure: true,
                      compulsoryArea: false,
                    ),
                    FormInputTextField(
                      hintText: tr("Name"),
                      controller: tfName,
                      obscure: false,
                      compulsoryArea: false,
                    ),
                    FormInputTextField(
                      hintText: tr("Lastname"),
                      controller: tfLastname,
                      obscure: false,
                      compulsoryArea: false,
                    ),
                    _UpdateProfileButton(
                      formKey: formKey,
                      defaultAdmin: widget.admin,
                      tfUsername: tfUsername,
                      tfPassword: tfPassword,
                      tfName: tfName,
                      tfLastname: tfLastname,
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

class _UpdateProfileButton extends StatelessWidget {
  late Admin defaultAdmin;
  List<TextEditingController> list = [];
  final TextEditingController tfUsername, tfPassword, tfName, tfLastname;
  GlobalKey<FormState> formKey;

  _UpdateProfileButton(
      {required this.formKey,
      required this.defaultAdmin,
      required this.tfUsername,
      required this.tfPassword,
      required this.tfName,
      required this.tfLastname}) {
    list.add(tfUsername);
    list.add(tfPassword);
    list.add(tfName);
    list.add(tfLastname);
  }

  @override
  Widget build(BuildContext context) {
    return CustomButton(
      action: () {
        _updateProfileProcess(context);
      },
      textColor: ProductColor.white,
      text: tr("Update"),
      backgroundColor: ProductColor.pink,
      fontSize: ResponsiveDesign.getScreenHeight() / 40,
    );
  }

  void resetTextFields(List<TextEditingController> list) {
    for (var e in list) {
      e.text = "";
    }
  }

  bool isAnyAreaFilled() {
    if (tfUsername.text.isNotEmpty ||
        tfPassword.text.isNotEmpty ||
        tfName.text.isNotEmpty ||
        tfLastname.text.isNotEmpty) {
      return true;
    }
    return false;
  }

  void _updateProfileProcess(BuildContext context) async {
    bool controlResult = formKey.currentState!.validate();
    if (controlResult) {
      if (isAnyAreaFilled()) {
        String username = tfUsername.text;
        String password = tfPassword.text;
        String name = tfName.text;
        String lastname = tfLastname.text;

        Admin admin = Admin(
          id: defaultAdmin.id,
          roleId: defaultAdmin.roleId,
          name: name.isNotEmpty ? name : defaultAdmin.name,
          lastname: lastname.isNotEmpty ? lastname : defaultAdmin.lastname,
          username: username.isNotEmpty ? username : defaultAdmin.username,
          password: password.isNotEmpty ? password : defaultAdmin.password,
        );
        ResponseEntity? respEntity;

        await HttpRequestAdmin.update(admin)
            .then((value) => respEntity = value);

        if (respEntity != null) {
          if (respEntity!.success) {
            context.read<ProfilUpdatedCubit>().setTrue();
            await SharedPrefUtils.setLoginDataUser(admin).then((value) {});
            Navigator.pop(
                context,
                MaterialPageRoute(
                    builder: (context) =>
                        AdminProfile(adminId: (defaultAdmin.id))));
            String msg = tr("Updated Successfuly");
            ScaffoldMessenger.of(context)
                .showSnackBar(CustomSnackBar.getSnackBar(msg));
          } else {
            ScaffoldMessenger.of(context)
                .showSnackBar(CustomSnackBar.getSnackBar(respEntity!.message));
          }
        }
      } else {
        String msg = tr("Must be filled at least one area to update profile");
        ScaffoldMessenger.of(context)
            .showSnackBar(CustomSnackBar.getSnackBar(msg));
      }
    }
  }
}
