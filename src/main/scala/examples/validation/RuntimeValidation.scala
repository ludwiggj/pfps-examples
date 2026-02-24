package examples.validation

import cats.data.{ EitherNel, ValidatedNel }
import cats.effect._
import cats.implicits._
import eu.timepit.refined.api._
import eu.timepit.refined.auto._
import eu.timepit.refined.numeric.Greater
import eu.timepit.refined.types.string.NonEmptyString
import io.estatico.newtype.macros._

import scala.util.control.NoStackTrace

object RuntimeValidation extends IOApp.Simple {

  def run: IO[Unit] = p9("", 4)

  // ----------------- Value classes -------------------
  import types._

  def showNameV(username: UserNameV, name: NameV, email: EmailV): String =
    s"""
      Hi ${name.value}! Your username is ${username.value}
      and your email is ${email.value}.
     """

  val badUserName = UserNameV("gvolpe@github.com")

  val p1: IO[Unit] =
    IO.println(
      showNameV(
        badUserName.copy(value = ""),
        NameV("12345"),
        EmailV("foo")
      )
    )

  // ----------------- Sealed abstract case classes -------------------

  def showNameP(username: UserNameP, name: NameP, email: EmailP): String =
    s"""
      Hi ${name.value}! Your username is ${username.value}
      and your email is ${email.value}.
     """

  //new UserNameP("jr") {} // this only works because it's in the same file
  // NameP("123") // does not compile

  val p2: IO[Unit] =
    (
      UserNameP("jr"),
      NameP("Joe Reef"),
      EmailP("joe@bar.com")
    ).traverseN { case (u, n, e) =>
      IO.println(showNameP(u, n, e))
    }.void

  // ----------------- Newtypes -------------------

  def showNameT(username: UserNameT, name: NameT, email: EmailT): String =
    s"""
      Hi ${name.value}! Your username is ${username.value}
      and your email is ${email.value}.
     """

  val p3: IO[Unit] =
    IO.println(
      showNameT(
        UserNameT("gvolpe@github.com"),
        NameT("12345"),
        EmailT("")
      )
    )

  // ----------------- Smart Constructors -------------------

  def mkUsername(value: String): Option[UserNameT] =
    (value.nonEmpty).guard[Option].as(UserNameT(value))

  def mkName(value: String): Option[NameT] =
    (value.nonEmpty).guard[Option].as(NameT(value))

  def mkEmail(value: String): Option[EmailT] =
    (value.contains("@")).guard[Option].as(EmailT(value))

  case object EmptyError   extends NoStackTrace
  case object InvalidEmail extends NoStackTrace

  val p4: IO[Unit] =
    (
      mkUsername("gvolpe").liftTo[IO](EmptyError),
      mkName("George").liftTo[IO](EmptyError),
      mkEmail("123").liftTo[IO](InvalidEmail)
    ).parMapN(showNameT)
      .flatMap(IO.println)

  //--------------- Auto unwrapping ----------------

  val p7: IO[Unit] =
    IO.println(">>>>>>>> Unwrapping Newtype <<<<<<<<") >>
      IO.println(AutoUnwrapping.raw)

  //--------------- Refined + Validated ----------------

  type GTFive = Int Refined Greater[5]
  object GTFive extends RefinedTypeOps[GTFive, Int]

  case class MyType(a: NonEmptyString, b: GTFive)

  def p8(a: String, b: Int): IO[Unit] = {
    val result =
      for {
        x <- NonEmptyString.from(a) // refineV[NonEmpty](a)
        y <- GTFive.from(b) // refineV[Greater[5]](b)
      } yield MyType(x, y)
    IO.println(result)
  }

  def p9(a: String, b: Int): IO[Unit] = {
    val result: EitherNel[String, MyType] =
      (NonEmptyString.from(a).toEitherNel, GTFive.from(b).toEitherNel)
        .parMapN(MyType.apply) // Validated conversion via Parallel
    IO.println(result)
  }

  def p10(a: String, b: Int): IO[Unit] = {
    val result: ValidatedNel[String, MyType] =
      (NonEmptyString.from(a).toValidatedNel, GTFive.from(b).toValidatedNel)
        .mapN(MyType.apply)
    IO.println(result)
  }
}

object types {
  // --- Value classes ---
  final case class UserNameV(value: String) extends AnyVal
  final case class NameV(value: String)     extends AnyVal
  final case class EmailV(value: String)    extends AnyVal

  // --- Sealed abstract case classes (copy is not available) ---
  sealed abstract case class UserNameP(value: String)
  object UserNameP {
    def apply(value: String): Option[UserNameP] =
      (value.nonEmpty).guard[Option].as(new UserNameP(value) {})
  }

  sealed abstract case class NameP(value: String)
  object NameP {
    def apply(value: String): Option[NameP] =
      (value.nonEmpty).guard[Option].as(new NameP(value) {})
  }

  sealed abstract case class EmailP(value: String)
  object EmailP {
    def apply(value: String): Option[EmailP] =
      (value.contains("@")).guard[Option].as(new EmailP(value) {})
  }

  // --- Sealed abstract classes (we need to add `val` to access `value`) ---
  sealed abstract class UserNameSA(val value: String)
  object UserNameSA {
    def apply(value: String): Option[UserNameSA] =
      (value.nonEmpty).guard[Option].as(new UserNameSA(value) {})
  }

  // --- Newtypes ---
  @newtype case class UserNameT(value: String)
  @newtype case class NameT(value: String)
  @newtype case class EmailT(value: String)
}

object AutoUnwrapping {
  import eu.timepit.refined.types.numeric.PosInt

  @newsubtype(optimizeOps = false) case class Numer(value: PosInt)

  val n1 = Numer(87)

  val raw: Int = n1 // double unwrapping
}
