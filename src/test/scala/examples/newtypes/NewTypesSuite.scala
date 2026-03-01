package examples.newtypes

import examples.newtypes.NewTypes._
import munit.FunSuite

class NewTypesSuite extends FunSuite {
  test("can construct empty username") {
    val name = Username("")
    // val bar = name.copy(value = "bar") // copy does not exist
                                          // value copy is not a member of examples.newtypes.NewTypes.Username
    assert(name.value == "")
  }
}