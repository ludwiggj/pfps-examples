package examples.state

import cats.effect.IO
import munit.CatsEffectSuite

class CounterSuite extends CatsEffectSuite {
  test("can construct a counter") {
      Counter.make[IO].flatMap { c =>
        for {
          _ <- c.get.assertEquals(0)
          _ <- c.increment
          _ <- c.get.assertEquals(1)
          _ <- c.increment.replicateA(5)
          _ <- c.get.assertEquals(6)
        } yield c
      }.flatMap { c =>
        c.get.assertEquals(6)
      }
  }

  test("can construct a live counter") {
      LiveCounter.make[IO].flatMap { c =>
        for {
          _ <- c.get.assertEquals(0)
          _ <- c.increment
          _ <- c.get.assertEquals(1)
          _ <- c.increment.replicateA(5)
          _ <- c.get.assertEquals(6)
        } yield c
      }.flatMap { c =>
        c.get.assertEquals(6)
      }
  }
}
