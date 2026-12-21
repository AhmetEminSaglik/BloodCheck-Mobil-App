import 'package:flutter/material.dart';

import 'package:bloodcheck/util/ProductColor.dart';

class TimerHours extends StatelessWidget {
  int hours;

  TimerHours({super.key, required this.hours});

  @override
  Widget build(BuildContext context) {
    return Container(
      child: Text(
        hours < 10 ? '0$hours' : hours.toString(),
        style: TextStyle(fontSize: 40, color: ProductColor.white),
      ),
    );
  }
}
