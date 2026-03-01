package examples.state

import examples.state.Sequential.{ioa, seq}
import munit.CatsEffectSuite

class SequentialSuite extends CatsEffectSuite {
  test("can run a state monad sequentially") {
    assertEquals(seq.run(1).value, (4, 12))
  }

  test("can run a state monad IO sequentially") {
    ioa.run(1).assertEquals((4, 12))
  }
}
