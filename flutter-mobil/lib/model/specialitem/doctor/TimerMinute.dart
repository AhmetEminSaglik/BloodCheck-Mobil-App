import 'package:flutter/material.dart';

import 'package:bloodcheck/util/ProductColor.dart';

class TimerMinute extends StatelessWidget {
  int mins;

  TimerMinute({super.key, required this.mins});

  @override
  Widget build(BuildContext context) {
    return Container(
      child: Text(
        mins < 10 ? '0$mins' : mins.toString(),
        style: TextStyle(fontSize: 40, color: ProductColor.white),
      ),
    );
  }
}
