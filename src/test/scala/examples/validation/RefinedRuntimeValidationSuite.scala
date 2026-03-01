package examples.validation

import cats.data.Validated._
import cats.data._
import cats.implicits._
import eu.timepit.refined._
import eu.timepit.refined.api.{Refined, RefinedTypeOps}
import eu.timepit.refined.auto._
import eu.timepit.refined.numeric.Greater
import eu.timepit.refined.predicates.all.NonEmpty
import eu.timepit.refined.types.string.NonEmptyString
import examples.newtypes.Person
import examples.newtypes.Person.{showNameR, showNameTR}
import munit.FunSuite

class RefinedRuntimeValidationSuite extends FunSuite {
  test("validate a non-empty string via refineV") {
    val result: Either[String, NonEmptyString] = refineV[NonEmpty]("a string")

    assertEquals(result, NonEmptyString("a string").asRight)
  }

  // from is preferred for type inference
  test("validate a non-empty string via from") {
    val result: Either[String, NonEmptyString] = NonEmptyString.from("a string")

    assertEquals(result, NonEmptyString("a string").asRight)
  }

  type GTFive = Int Refined Greater[5]

  object GTFive extends RefinedTypeOps[GTFive, Int]

  test("from for a custom refined type") {
    assertEquals(GTFive.from(33).map(_.value), 33.asRight)
  }

  case class MyType(a: NonEmptyString, b: GTFive)

  def validate(a: String, b: Int): ValidatedNel[String, MyType] = {
    (
      NonEmptyString.from(a).toValidatedNel,
      GTFive.from(b).toValidatedNel
    ).mapN(MyType.apply)
  }

  test("validation with error accumulation succeeds") {
    val expected = Valid(MyType(NonEmptyString("bob"), GTFive(26)))
    assertEquals(validate("bob", 26), expected)
  }

  test("validation accumulates errors on failure") {
    val expected = Invalid(
      NonEmptyList.of(
        "Predicate isEmpty() did not fail.",
        "Predicate failed: (2 > 5)."
      )
    )
    assertEquals(validate("", 2), expected)
  }

  def validateInParallel(a: String, b: Int): EitherNel[String, MyType] = {
    (
      NonEmptyString.from(a).toEitherNel,
      GTFive.from(b).toEitherNel
    ).parMapN(MyType.apply)
  }

  test("validation in parallel with error accumulation succeeds") {
    val expected = MyType(NonEmptyString("bob"), GTFive(26)).asRight
    assertEquals(validateInParallel("bob", 26), expected)
  }

  test("validation in parallel accumulates errors on failure") {
    val expected = NonEmptyList
      .of(
        "Predicate isEmpty() did not fail.",
        "Predicate failed: (2 > 5)."
      )
      .asLeft

    assertEquals(validateInParallel("", 2), expected)
  }

  test("create a person using verbose constructor") {
    val expected = Person(
      username = Person.UserName("ludwiggj"),
      name = Person.Name("Graeme"),
      email = Person.Email("g@g.com")
    ).asRight

    val person = Person.mkPersonVerbose(
      u = "ludwiggj",
      n = "Graeme",
      e = "g@g.com"
    )

    assertEquals(person, expected)
  }

  test("get a list of errors when attempt to incorrectly create a person using verbose constructor") {
    val expected = NonEmptyList
      .of(
        "Predicate isEmpty() did not fail.",
        "Predicate (!(g == @) && !(g == @) && !(. == @) && !(c == @) && !(o == @) && !(m == @)) did not fail."
      )
      .asLeft

    val person = Person.mkPersonVerbose(
      u = "",
      n = "Graeme",
      e = "gg.com"
    )

    assertEquals(person, expected)
  }

  test("show a person") {
    val expected = "Hi Graeme! Your username is ludwiggj and your email is g@g.com."

    val person = Person.mkPersonVerbose(
      u = "ludwiggj",
      n = "Graeme",
      e = "g@g.com"
    )

    assertEquals(person.map(showNameTR), expected.asRight)
  }

  test("show a person 2") {
    val expected = "Hi Graeme! Your username is ludwiggj and your email is g@g.com."

    assertEquals(showNameR("ludwiggj", "Graeme", "g@g.com"), expected)
  }

  test("create a person using mkPersonV1") {
    val expected = Person(
      username = Person.UserName("ludwiggj"),
      name = Person.Name("Graeme"),
      email = Person.Email("g@g.com")
    ).asRight

    val person = Person.mkPersonV1(
      u = "ludwiggj",
      n = "Graeme",
      e = "g@g.com"
    )

    assertEquals(person, expected)
  }

  test("get a list of errors when attempt to incorrectly create a person using mkPersonV1") {
    val expected = NonEmptyList
      .of(
        "Predicate isEmpty() did not fail.",
        "Predicate (!(g == @) && !(g == @) && !(. == @) && !(c == @) && !(o == @) && !(m == @)) did not fail."
      )
      .asLeft

    val person = Person.mkPersonV1(
      u = "",
      n = "Graeme",
      e = "gg.com"
    )

    assertEquals(person, expected)
  }

  test("create a person using mkPersonV2") {
    val expected = Person(
      username = Person.UserName("ludwiggj"),
      name = Person.Name("Graeme"),
      email = Person.Email("g@g.com")
    ).asRight

    val person = Person.mkPersonV2(
      u = "ludwiggj",
      n = "Graeme",
      e = "g@g.com"
    )

    assertEquals(person, expected)
  }

  test("get a list of errors when attempt to incorrectly create a person using mkPersonV2") {
    val expected = NonEmptyList
      .of(
        "Predicate isEmpty() did not fail.",
        "Predicate (!(g == @) && !(g == @) && !(. == @) && !(c == @) && !(o == @) && !(m == @)) did not fail."
      )
      .asLeft

    val person = Person.mkPersonV2(
      u = "",
      n = "Graeme",
      e = "gg.com"
    )

    assertEquals(person, expected)
  }
}
