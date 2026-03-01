package examples.state

import cats.effect._
import cats.effect.std.{ Semaphore, Supervisor }
import examples.state.LeakyState.sem

import scala.concurrent.duration._

object Regions2 extends IOApp.Simple {

  // This example models two different programs that concurrently acquire a permit and perform
  // some expensive task.
  val randomSleep: IO[Unit] =
    IO(scala.util.Random.nextInt(100)).flatMap { ms =>
      IO.sleep((ms + 700).millis)
    }.void

  def launchMissiles(sem: Semaphore[IO]): IO[Unit] =
    sem.permit.surround {
      IO.println("Launching missiles") >>
        IO.sleep(3.seconds) >>
        IO.println("Missiles launched, releasing lock")
    }

  def p1(sem: Semaphore[IO]): IO[Unit] =
    sem.permit.surround(IO.println("Running P1")) >> randomSleep

  def p2(sem: Semaphore[IO]): IO[Unit] =
    sem.permit.surround(IO.println("Running P2")) >> randomSleep

  def run: IO[Unit] = {
    // Supervisor supports fire & forget semantics
    Supervisor[IO].use { s =>
      // A Semaphore with one permit.
      Semaphore[IO](1).flatMap { sem =>
        // The flatMap operation denotes the area of sharing
        // This is one of the main reasons why all the concurrent data structures are wrapped in
        // F when we create a new one. Ref, Deferred, Semaphore, and similar data structures in
        // other functional frameworks.
        s.supervise(launchMissiles(sem)).void *>
          s.supervise(p1(sem).foreverM).void *>
          s.supervise(p2(sem).foreverM).void *>
          IO.sleep(5.seconds).void
      }
    }
  }

}
