package examples.newtypes

import eu.timepit.refined.api.Refined
import eu.timepit.refined.auto._
import eu.timepit.refined.collection.Contains
import eu.timepit.refined.types.string.NonEmptyString
import io.estatico.newtype.macros._

object newts {
  @newtype case class Username(value: String)
  @newtype case class Email(value: String)

  val foo = Username("gvolpe")

  //val bar = foo.copy(value = "") // copy does not exist
}

object refinement {
  type Username = String Refined Contains['g']

  def foo(username: Username): String =
    username.value

  foo("gvolpe")
}

object refinednewts {
  @newtype case class Brand(value: NonEmptyString)
  @newtype case class Category(value: NonEmptyString)

  val bar: Brand = Brand("a")
}
