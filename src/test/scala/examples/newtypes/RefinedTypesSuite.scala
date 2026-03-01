package examples.newtypes

import examples.newtypes.RefinedTypes._
import munit.FunSuite
import eu.timepit.refined.auto._

class RefinedTypesSuite extends FunSuite {
  test("refined experiments") {
    val validName: Username = "graeme"

    // Does not compile
    // val invalidName: Username = "bob"

    // Does not compile
    // val result1 = lookup("")

    // Does not compile
    // val result2 = lookup("yo")

    val result = lookup("graeme")

    assert(result == None)
  }
}