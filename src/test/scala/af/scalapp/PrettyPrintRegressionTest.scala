package af.scalapp

import java.io.{ByteArrayOutputStream, PrintStream}

import org.junit.Assert._
import org.junit.Test

import scala.collection.mutable

/**
  * Checks the exact output of ps() and the results of CollectionLike
  */
class PrettyPrintRegressionTest {

  private def check(obj: Any, lines: String*): Unit =
    assertEquals(lines.map(_ + PrettyPrint.nl).mkString, PrettyPrint.ps(obj))

  @Test def nulls(): Unit = {
    check(null, "null")
    check(List(null, 1), "[null,1]")
    check(List(null, List(1, 2)), "[", "  null", "  [1,2]", "]")
  }

  @Test def iteratorsAreNotConsumed(): Unit = {
    val top = Iterator(1, 2, 3).filter(_ > 0)
    val nested = Iterator(1, 2, 3).filter(_ > 0)
    val out = new ByteArrayOutputStream
    val returned = Console.withOut(new PrintStream(out))(top.pp)
    assertEquals("<iterator>" + PrettyPrint.nl, out.toString)
    check(List(nested), "[<iterator>]")
    check(List(nested, List(1)), "[", "  <iterator>", "  [1]", "]")
    assertEquals(List(1, 2, 3), returned.toList)
    assertEquals(List(1, 2, 3), nested.toList)
  }

  @Test def smallNestedCollections(): Unit = {
    check(List(List(1)), "[", "  [1]", "]")
    check(List(Array(1)), "[", "  [1]", "]")
    check(List(Vector(1)), "[", "  [1]", "]")
    check(List(Set(1)), "[", "  {1}", "]")
    check(List(Array[Int](), Vector(), Nil), "[", "  []", "  []", "  []", "]")
  }

  @Test def mutableCollections(): Unit = {
    check(mutable.Map(1 -> 2), "<", "  (1,2)", ">")
    check(mutable.Set(1), "{1}")
    check(mutable.ArrayBuffer(1, 2), "[1,2]")
  }

  @Test def otherTypes(): Unit = {
    check(42, "42")
    check((1, "a"), "(1,a)")
    check(Some(42), "[42]")
    check(None, "[]")
    check(List(1, 2).view.map(_ * 10), "[10,20]")
  }

  @Test def headSampleTail(): Unit = {
    val coll = new CollectionLike[Int] {
      def asList(): List[Int] = (1 to 100).toList
    }
    assertEquals(List(1, 2, 99, 100), coll.headSampleTail("2;0;2"))
    assertEquals((1 to 100).toList, coll.headSampleTail("50;0;50"))
    val res = coll.headSampleTail("2;3;2")
    assertEquals(7, res.distinct.size)
    assertEquals(List(1, 2), res.take(2))
    assertEquals(List(99, 100), res.takeRight(2))
    assertTrue(res.slice(2, 5).forall(n => n > 2 && n < 99))
  }
}
