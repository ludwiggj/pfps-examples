package examples.state

import cats.Functor
import cats.effect.kernel.Ref
import cats.syntax.all._

trait Counter[F[_]] {
  def increment: F[Unit]
  def get: F[Int]
}

// Define an interpreter
object Counter {
  // make is a smart constructor. It's impossible for the Ref to be accessed outside of it.
  // This ensures that the state cannot leak. If the Ref was an argument to the smart
  // constructor, it could be potentially misused in other places.
  // Since the creation of a Ref is effectful (it allocates a mutable reference), the
  // constructor returns F[Counter[F]], which needs to be flatmapped at call site to create
  // and access the inner Counter[F].
  def make[F[_]: Functor: Ref.Make]: F[Counter[F]] =
    Ref.of[F, Int](0).map { ref =>
      new Counter[F] {
        def increment: F[Unit] = ref.update(_ + 1)
        def get: F[Int]   = ref.get
      }
    }
}
