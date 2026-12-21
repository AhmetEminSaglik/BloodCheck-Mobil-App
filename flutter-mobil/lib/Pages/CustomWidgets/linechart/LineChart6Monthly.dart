import 'package:bloodcheck/core/i18n/tr.dart';
import 'package:bloodcheck/Pages/CustomWidgets/linechart/BaseLineChart.dart';
import 'package:fl_chart/fl_chart.dart';

class LineChart6Monthly extends BaseLineChart {
  double rangeIndex = 180;

  LineChart6Monthly(
      {super.key, required super.baseLineChartPreData,
      required super.checkBoxVisibleBloodResultContent,
      super.aspectRadio}) {
    extraMsg = tr("Not Implemented Yet");
  }

  @override
  LineChartData getLineChartData() {
    return LineChartData();
  }
}
