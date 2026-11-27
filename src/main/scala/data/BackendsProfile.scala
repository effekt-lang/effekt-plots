package data

import plots.ProfileStacked
import scala.scalajs.js
import typings.chartJs.mod.*
import utils.{AnnotationContext, Fields, Json, ProfileMetric}

class BackendsProfile(val profileData: Fields[Fields[ProfileMetric]], backend: String)(implicit annotationContext: AnnotationContext) extends ProfileStacked {
  override def chartTitle: String = s"Memory Profile for $backend Backend"
  override def xLabel = "time in billion instructions"
  override def yLabel = "heap usage in kilobyte"

  private lazy val resolution = 100

  private lazy val profiles = profileData.getOrElse(backend, js.Dictionary.empty[ProfileMetric])
  private lazy val benchmarks = Json.keys(profiles).filter(benchmark => profiles(benchmark).time.isDefined)
  private lazy val endTime = benchmarks.flatMap(benchmark => profiles(benchmark).time.get.lastOption).maxOption.getOrElse(0.0)
  private lazy val times = js.Array((0 to resolution).map(_ * endTime / resolution)*)

  private def heapAt(profile: ProfileMetric, time: Double): Double = {
    val snapshotTimes = profile.time.get
    val index = snapshotTimes.lastIndexWhere(_ <= time)
    if (index < 0 || time > snapshotTimes.last) 0.0 else profile.heap.get(index) / 1024
  }

  override def tooltipBody(index: Int) = benchmarks.map(benchmark => s"$benchmark: ${profiles(benchmark).arg}")

  def chartDataOpt = if (benchmarks.isEmpty || endTime == 0) None else Some(new ChartData {
    labels = times.map(time => f"${time / 1e9}%.2f")
    datasets = benchmarks.map { benchmark =>
      new ChartDataSets {
        label = benchmark
        data = times.map(time => heapAt(profiles(benchmark), time))
        backgroundColor = colorScheme.nextColor()
      }
    }
  })
}
