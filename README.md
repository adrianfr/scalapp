# scalapp

A small pretty-printer for nested Scala collections, made for debugging.

`import af.scalapp._` adds `.pp` to every value. It prints the value, indented by nesting level, and
**returns the same value**, so you can drop it into the middle of an expression without changing the result.

- Handles any nesting of collections, arrays, maps, tuples, case classes and options
- Optional labels for each nesting level
- No dependencies beyond the Scala standard library
- Builds for Scala 2.13 and Scala 3

## Examples

### Print nested data

```scala
import af.scalapp._

val orders = Map(
  "alice" -> List(("book", 2), ("pen", 10)),
  "bob"   -> List(("lamp", 1))
)

println(orders)
// Map(alice -> List((book,2), (pen,10)), bob -> List((lamp,1)))

orders.pp
```

```
<
  (
    alice
    [
      (book,2)
      (pen,10)
    ]
  )
  (
    bob
    [
      (lamp,1)
    ]
  )
>
```

A collection with no nested collections stays on one line.

### Look inside a chain of operations

```scala
val total = List(1, 2, 3, 4)
  .filter(_ % 2 == 0).pp("evens")
  .map(_ * 10).pp("scaled")
  .sum
// total is 60
```

```
[evens: 2,4]
[scaled: 20,40]
```

### Label each level

Separate the labels for each nesting level with `/`. End a label with `#` to number the elements.

```scala
List(List(1, 2), List(3, 4)).pp("matrix/row#")
```

```
[matrix: 
  [row #0: 1,2]
  [row #1: 3,4]
]
```

### Print something derived from the value

`ppf` applies a function and prints its result, but still returns the original value.

```scala
val fruit = List("apple", "fig", "banana").ppf(_.map(_.length), "lengths")
// fruit is List(apple, fig, banana)
```

```
[lengths: 5,3,6]
```

### Get a string instead

`ps` returns the text without printing it, for example to send it to a logger.

```scala
val text: String = List(1, 2, 3).ps("xs")   // "[xs: 1,2,3]" and a line break
```

## Methods

| Method | Prints | Returns |
|---|---|---|
| `x.pp`, `x.pp(labels)` | `x` | `x` |
| `x.ppf(f)`, `x.ppf(f, labels)` | `f(x)` | `x` |
| `x.ps`, `x.ps(labels)` | nothing | the formatted string |

## Output format

| Type | Example | Output |
|---|---|---|
| Sequences, arrays | `Array(1, 2)` | `[1,2]` |
| Sets | `Set(1, 2)` | `{1,2}` |
| Maps | `Map(1 -> "a")` | `<` `>` around one `(key,value)` per line |
| Tuples, case classes | `(1, "a")` | `(1,a)` |
| Options | `Some(1)`, `None` | `[1]`, `[]` |
| Iterators | `Iterator(1, 2)` | `<iterator>` |
| Anything else | `42`, `null` | its `toString`, or `null` |

Good to know:

- Iterators are not expanded, because that would use them up.
- Case classes print their values, but not the class or field names.
- Collections are printed in full, so don't call `pp` on an infinite `LazyList`. Limit it first: `xs.ppf(_.take(10))`.

## Your own collection types

Extend `CollectionLike` to have a class of your own printed as a collection:

```scala
class Ring(items: Int*) extends CollectionLike[Int] {
  def asList(): List[Int] = items.toList
}

new Ring(1, 2, 3).pp   // [1,2,3]
```

It also adds methods for picking out part of a large collection:

```scala
val ring = new Ring((1 to 100): _*)

ring.head(3)                  // the first 3
ring.headSample("2;3")        // the first 2, then 3 random others
ring.headSampleTail("2;3;2")  // the first 2, 3 random from the middle, the last 2
```

## Build

You need JDK 17 or newer and [sbt](https://www.scala-sbt.org/).

```
git clone https://github.com/adrianfr/scalapp.git
cd scalapp

sbt console    # try it in a REPL
sbt +test      # test on both Scala versions
sbt +package   # build both jars
```

To use it in an sbt project, copy the jar for your Scala version into that project's `lib/` folder:

- Scala 2.13: `target/out/jvm/scala-2.13.18/scala-pp/scala-pp_2.13-2.0.jar`
- Scala 3.10 or newer: `target/out/jvm/scala-3.10.1/scala-pp/scala-pp_3-2.0.jar`
