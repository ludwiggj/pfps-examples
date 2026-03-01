package examples.state

import cats.data._
import cats.effect._

// State monad
object Sequential {

  val nextInt: State[Int, Int] =
    State(s => (s + 1, s * 2))

  def seq: State[Int, Int] =
    for {
      n1 <- nextInt // 2, 2
      n2 <- nextInt // 3, 4
      n3 <- nextInt // 4, 6
    } yield n1 + n2 + n3

  val ioNextInt: StateT[IO, Int, Int] =
    StateT(s => IO.pure(s + 1 -> s * 2))

  val ioa: StateT[IO, Int, Int] =
    for {
      n1 <- ioNextInt
      n2 <- ioNextInt
      n3 <- ioNextInt
    } yield n1 + n2 + n3
}
