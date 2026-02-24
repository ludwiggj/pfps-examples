package examples.newtypes

import eu.timepit.refined.types.string.NonEmptyString
import io.estatico.newtype.macros._

object RefinedNewTypes {
  @newtype case class Brand(value: NonEmptyString)
}
