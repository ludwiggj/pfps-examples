package examples.newtypes

import cats.data.EitherNel
import cats.implicits._
import eu.timepit.refined.api.{ Refined, Validate }
import eu.timepit.refined.refineV
import io.estatico.newtype.Coercible
import io.estatico.newtype.ops._

object NewtypeRefinedOps {
  final class NewtypePartiallyApplied[A, T](raw: T) {
    def validate[P](implicit
        c: Coercible[Refined[T, P], A],
        v: Validate[T, P]
    ): EitherNel[String, A] =
      refineV[P](raw).toEitherNel.map(_.coerce[A])
  }

  implicit class NewtypeOps[T](raw: T) {
    def as[A]: NewtypePartiallyApplied[A, T] = new NewtypePartiallyApplied[A, T](raw)
  }

  final class NewtypeRefinedPartiallyApplied[A] {
    def apply[T, P](raw: T)(implicit
        c: Coercible[Refined[T, P], A],
        v: Validate[T, P]
    ): EitherNel[String, A] =
      refineV[P](raw).toEitherNel.map(_.coerce[A])
  }

  def validate[A]: NewtypeRefinedPartiallyApplied[A] = new NewtypeRefinedPartiallyApplied[A]
}
