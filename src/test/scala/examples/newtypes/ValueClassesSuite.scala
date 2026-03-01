package examples.newtypes

import cats.implicits.{ catsSyntaxOptionId, catsSyntaxTuple2Semigroupal, toTraverseOps }
import examples.newtypes.ValueClasses.{Email, User, Username, lookup, mkEmail, mkUsername}
import munit.CatsEffectSuite

class ValueClassesSuite extends CatsEffectSuite {
  test("cannot construct empty username") {
    assert(mkUsername("") == Option.empty)
  }

  test("cannot construct email that does not contain an @") {
    assert(mkEmail("aeinsteinresearch.com") == Option.empty)
  }

  test("cannot look up a user with an empty username") {
    val foo =
      (
        mkUsername(""),
        mkEmail("aeinstein@research.com")
      ).mapN { case (username, email) =>
        lookup(username, email)
      }.sequence.map(_.flatten)

    foo.assertEquals(Option.empty)
  }

  test("can look up a user") {
    val foo =
      (
        mkUsername("aeinstein"),
        mkEmail("aeinstein@research.com")
      ).mapN { case (username, email) =>
        lookup(username, email)
      }.sequence.map(_.flatten)

    foo.assertEquals(User(Username("aeinstein"), Email("aeinstein@research.com")).some)
  }

  test("can look up a user but then blank the username") {
    val foo =
      (
        mkUsername("aeinstein"),
        mkEmail("aeinstein@research.com")
      ).mapN { case (username, email) =>
        lookup(username.copy(value = ""), email)
      }.sequence.map(_.flatten)

    foo.assertEquals(User(Username(""), Email("aeinstein@research.com")).some)
  }
}