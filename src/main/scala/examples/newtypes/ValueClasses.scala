package examples.newtypes

import cats.effect.IO
import cats.implicits.{catsSyntaxOptionId, catsSyntaxTuple2Semigroupal, none}

object ValueClasses {
  case class User(username: Username, email: Email)

  // Smart constructor - not used here
  def mkUser(username: String, email: String): Option[User] =
    (mkUsername(username), mkEmail(email)).mapN(User.apply)

  case class Username private (value: String) extends AnyVal

  // Smart constructor
  def mkUsername(value: String): Option[Username] =
    if (value.nonEmpty) Username(value).some
    else none[Username]

  case class Email private (value: String) extends AnyVal

  // Smart constructor
  def mkEmail(value: String): Option[Email] =
    if (value.contains("@")) Email(value).some
    else none[Email]

  def lookup(username: Username, email: Email): IO[Option[User]] =
    IO.pure(User(username, email).some)
}
