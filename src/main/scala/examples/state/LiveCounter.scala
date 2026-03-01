package examples.state

import cats.Functor
import cats.effect.kernel.Ref
import cats.syntax.all._

class LiveCounter[F[_]] private(ref: Ref[F, Int]) extends Counter[F] {
  override def increment: F[Unit] = ref.update(_ + 1)
  override def get: F[Int] = ref.get
}

// Define an interpreter
object LiveCounter {
  def make[F[_]: Functor: Ref.Make]: F[Counter[F]] =
    Ref.of[F, Int](0).map { ref =>
      new LiveCounter(ref)
    }
}
