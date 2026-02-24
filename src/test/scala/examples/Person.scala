package examples

import cats.data.EitherNel
import cats.implicits._
import eu.timepit.refined.api.{ Refined, RefinedTypeOps, Validate }
import eu.timepit.refined.collection.Contains
import eu.timepit.refined.refineV
import eu.timepit.refined.types.string.NonEmptyString
import examples.Person.{ Email, Name, UserName }
import io.estatico.newtype.macros.newtype

object Person {
  type UserNameR = NonEmptyString

  object UserNameR extends RefinedTypeOps[UserNameR, String]

  type NameR = NonEmptyString

  object NameR extends RefinedTypeOps[NameR, String]

  type EmailR = String Refined Contains['@']

  object EmailR extends RefinedTypeOps[EmailR, String]

  // --- Newtypes + Refinement types ---
  @newtype case class UserName(value: UserNameR)

  @newtype case class Name(value: NameR)

  @newtype case class Email(value: EmailR)

  def mkPersonVerbose(u: String, n: String, e: String): EitherNel[String, Person] = {
    (
      UserNameR.from(u).toEitherNel.map(UserName.apply),
      NameR.from(n).toEitherNel.map(Name.apply),
      EmailR.from(e).toEitherNel.map(Email.apply)
    ).parMapN(Person.apply)
  }

  def showNameR(username: UserNameR, name: NameR, email: EmailR): String =
    s"Hi ${name.value}! Your username is ${username.value} and your email is ${email.value}."

  def showNameTR(person: Person): String =
    s"Hi ${person.name.value}! Your username is ${person.username.value} and your email is ${person.email.value}."

  def mkPersonV1(u: String, n: String, e: String): EitherNel[String, Person] = {
    import NewtypeRefinedOps._
    (
      validate[UserName](u),
      validate[Name](n),
      validate[Email](e)
    ).parMapN(Person.apply)
  }

  def mkPersonV2(u: String, n: String, e: String): EitherNel[String, Person] = {
    import NewtypeRefinedOps._
    (
      u.as[UserName].validate,
      n.as[Name].validate,
      e.as[Email].validate
    ).parMapN(Person.apply)
  }
}

case class Person(
    username: UserName,
    name: Name,
    email: Email
)
