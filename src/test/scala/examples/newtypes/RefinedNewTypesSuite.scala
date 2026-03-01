package examples.newtypes

import examples.newtypes.RefinedNewTypes._
import munit.FunSuite
import eu.timepit.refined.auto._

class RefinedNewTypesSuite extends FunSuite {
  test("refined new type experiments") {
    val b = Brand("a brand")

    // Does not compile
    // val notABrand = Brand("")

    assert(b.value.value == "a brand")
  }
}