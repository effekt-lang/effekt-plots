package plots

import typings.chartJs.mod.*
import scala.scalajs.js

trait ProfileStacked extends Generic {
  def chartDataOpt: Option[ChartData]

  def chartTitle = "Stacked Profile Chart"
  def xLabel = "x axis"
  def yLabel = "y axis"

  override def annotationPlugin(chart: Chart, easing: Easing, options: js.UndefOr[Any]): Unit = ()

  private def chartScales = new ChartScales {
    xAxes = js.Array(
      new ChartXAxe {
        `type` = "category"
        scaleLabel = new ScaleTitleOptions {
          display = true
          labelString = xLabel
        }
      }
    )
    yAxes = js.Array(
      new ChartYAxe {
        `type` = yAxisType
        ticks = new TickOptions {
          beginAtZero = true
        }
        stacked = true
        scaleLabel = new ScaleTitleOptions {
          display = true
          labelString = yLabel
        }
      }
    )
  }

  val chartConfigOpt = chartDataOpt.map { chartData =>
    new ChartConfiguration {
      `type` = ChartType.line
      data = chartData
      options = chartOptions(chartScales, Some(lineElements))
    }
  }
}
