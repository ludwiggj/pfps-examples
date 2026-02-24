package examples.newtypes

import io.estatico.newtype.macros._
import io.estatico.newtype.ops.toCoercibleIdOps

object NewTypes {
  @newtype case class Username(value: String)
  @newtype case class Email(value: String)

  // anti-pattern
  val fred = "fred".coerce[Username]
}