import sbt._

object Dependencies {

  object V {
    val cats       = "2.13.0"
    val catsEffect = "3.6.3"
    val catsMtl    = "1.6.0"
    val derevo     = "0.14.0"
    val fs2        = "3.12.2"
    val monocle    = "3.3.0"
    val newtype    = "0.4.4"
    val refined    = "0.11.3"
    val tofu       = "0.14.0"

    val kindProjector    = "0.13.4"
    val organizeImports  = "0.6.0"

    val munit = "1.2.2"
    val munitCatsEffect = "2.1.0"
  }

  object Libraries {
    def derevo(artifact: String): ModuleID = "tf.tofu" %% s"derevo-$artifact" % V.derevo

    val cats       = "org.typelevel" %% "cats-core"   % V.cats
    val catsEffect = "org.typelevel" %% "cats-effect" % V.catsEffect
    val catsMtl    = "org.typelevel" %% "cats-mtl"    % V.catsMtl
    val fs2        = "co.fs2"        %% "fs2-core"    % V.fs2

    val derevoCats          = derevo("cats")
    val derevoCirceMagnolia = derevo("circe-magnolia")
    val derevoTagless       = derevo("cats-tagless")

    val tofu = "tf.tofu" %% "tofu-core-higher-kind" % V.tofu

    val refinedCore = "eu.timepit" %% "refined"      % V.refined
    val refinedCats = "eu.timepit" %% "refined-cats" % V.refined

    val newtype  = "io.estatico"       %% "newtype"        % V.newtype

    val monocleCore  = "dev.optics" %% "monocle-core"  % V.monocle
    val monocleMacro = "dev.optics" %% "monocle-macro" % V.monocle

    // Scalafix rules
    val organizeImports = "com.github.liancheng" %% "organize-imports" % V.organizeImports

    val munit = "org.scalameta" %% "munit" % V.munit % Test

    // See https://typelevel.org/munit-cats-effect/
    val munitCatsEffect = "org.typelevel" %% "munit-cats-effect" % V.munitCatsEffect % Test
  }

  object CompilerPlugins {
    val kindProjector = compilerPlugin(
      "org.typelevel" %% "kind-projector" % V.kindProjector cross CrossVersion.full
    )
  }
}
