package examples.newtypes

import eu.timepit.refined.api.Refined
import eu.timepit.refined.collection.Contains
import examples.newtypes.ValueClasses.User

object RefinedTypes {
  type Username = String Refined Contains['g']

  def foo(username: Username): String =
    username.value

  def lookup(username: Username): Option[User] = Option.empty
}
