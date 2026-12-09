# Topic 11 · ArrayList and the collections: lecture

An array has one big weakness: its length is fixed the moment you create it. Real programs rarely know in advance
how many songs, students or measurements they will get. Lecture 11 of PAZ1a answers this with the **Java Collections
Framework**: ready-made classes that grow and shrink for you. The most important one, and the one you will use in
almost every program from now on, is `ArrayList`. This lecture explains it in depth (what it is in memory, every
method, the traps of wrapper classes and of removing while you walk) and then covers the rest of lecture 11:
interfaces, `LinkedList`, `equals` and `hashCode`, sets and maps.

**You need:** loops (topic 03), arrays (05), objects (07), references (08), inheritance and `Object` (09), and Strings
with `equals` ([strings lecture](topic-11-strings.md)).
**Practise with:** recap 11 `ListBasics` (warm-up), then exercise 11 `Playlist` + `Song` (harder).
**Pictures:** every section below opens with its own lecture picture, made to explain that section at the
board; [diagram 11 · ArrayList](../diagrams/README.md#11--arraylist--collections) sums the topic up on one page.
**Stuck on an exercise?** The [ArrayList guide](../diagrams/topic-11-lists-guide.md) has step-by-step hints.

**How to read this:** type the small examples into IntelliJ (a `main` method) or into *jshell* (it comes with the
JDK, and `java.util` is already imported there) and predict the output **before** you run it. When your prediction
is wrong, you have just found something worth learning.

## Contents

1. [Why arrays are not enough](#1-why-arrays-are-not-enough)
2. [`ArrayList`: an array that grows](#2-arraylist-an-array-that-grows)
3. [The methods, one group at a time](#3-the-methods-one-group-at-a-time)
4. [Primitive values in a list: wrapper classes and autoboxing](#4-primitive-values-in-a-list-wrapper-classes-and-autoboxing)
5. [Walking a list, and changing it while you walk](#5-walking-a-list-and-changing-it-while-you-walk)
6. [Lists of objects: arrows, HAS-A and copies](#6-lists-of-objects-arrows-has-a-and-copies)
7. [`equals` and `hashCode`: when are two objects "the same"?](#7-equals-and-hashcode-when-are-two-objects-the-same)
8. [`List`, `ArrayList`, `LinkedList`: interfaces](#8-list-arraylist-linkedlist-interfaces)
9. [Sets and maps](#9-sets-and-maps)
10. [Ready-made algorithms: `Collections`](#10-ready-made-algorithms-collections)
11. [Problem-solving patterns, with worked examples](#11-problem-solving-patterns-with-worked-examples)
12. [Common mistakes](#12-common-mistakes)
13. [Cheat sheet: speed of the common operations](#13-cheat-sheet-speed-of-the-common-operations)
14. [Check yourself](#14-check-yourself)
15. [Going further](#15-going-further)

---

## 1. Why arrays are not enough

![Lecture picture for sections 1-2: the fixed array, ArrayList growing, a list in memory, array vs ArrayList](../diagrams/11-lecture-01-array-to-arraylist.png)

```java
String[] guests = new String[3];   // room for exactly 3 names, forever
```

The length of an array is decided by `new` and **never changes**. A fourth guest does not fit. Before collections,
programmers used two tricks, and both are worth knowing because `ArrayList` is built from them:

1. **Make a new, bigger array and copy.** Create an array of the new length, copy every element over, then move the
   variable's arrow to the new array. Correct, but you have to write (and debug) the copying every time.
2. **Make the array "big enough" and count.** Create, say, `new String[1000]` and keep an `int count` of how many
   cells are really used. Cells `0 … count - 1` are valid, the rest are free. Adding means
   `guests[count] = name; count++;`. But what is "big enough"? 1000 wastes memory for 3 guests and is too small for
   1001.

`ArrayList` combines both tricks and hides them inside a class: it keeps an array plus a count, and when the array is
full it makes a bigger one and copies. You just call `add`.

---

## 2. `ArrayList`: an array that grows

```java
import java.util.ArrayList;   // ArrayList lives in the package java.util, so it must be imported
import java.util.List;

List<String> words = new ArrayList<>();   // an empty list of Strings
words.add("good");
words.add("day");
System.out.println(words);                // [good, day]
System.out.println(words.size());         // 2
System.out.println(words.get(1));         // day
```

### The type in angle brackets

`ArrayList` is a **generic** class: between `<` and `>` you say what type of elements the list holds.
`ArrayList<String>` is a list of Strings, `ArrayList<Song>` a list of songs. The compiler then checks every `add`:

```java
words.add("hello");   // OK
words.add(42);        // does not compile: 42 is not a String
String w = words.get(0);   // no cast needed: the compiler knows every element is a String
```

The empty `<>` on the right (the *diamond*) means "the same type as on the left". The lecture slides write it out in
full, `new ArrayList<String>()`; both mean the same thing.

Only **classes** may go between the brackets, never primitive types: `ArrayList<int>` does not compile. Section 4
shows what to do instead.

### Why `List<String> words = new ArrayList<>()`?

The variable has the type `List` (an *interface*, section 8), the object is an `ArrayList`. That is the usual style:
the code that uses `words` only needs "something that behaves like a list", so it works with any kind of list.
`ArrayList<String> words = new ArrayList<>();` also works; you will see both.

### What it looks like in memory

An `ArrayList` object holds two things: an ordinary array (`elementData`) and the number of elements really in
the list (`size`). The array is usually longer than `size`: the extra cells are free room for the next `add`.

```
STACK                       HEAP
┌───────────────────┐       ┌───────────────── ArrayList @0x40 ─────────────────┐
│ words  [ 0x40 ]───┼──────►│ size = 2                                          │
└───────────────────┘       │ elementData ──► [ • ][ • ][   ][   ] … [   ]      │   capacity 10
                            └───────────────────┼────┼──────────────────────────┘
                                                │    └─────────────┐
                                                ▼                  ▼
                                              "good"             "day"      (String objects)
```

- **size** = how many elements the list has (what `size()` returns). Valid indexes are `0 … size() - 1`.
- **capacity** = how long the inner array is. You never see it and never need it.
- When the array is full, `add` creates a new array about **1.5 times longer**, copies the arrows over and drops the
  old array. That copying is rare, so `add` at the end is fast **on average** (section 13).
- Every cell holds an **arrow** to an object, never the object itself. A list of 1000 songs is 1000 arrows.

See [diagram 11 · ArrayList](../diagrams/README.md#11--arraylist--collections), section A, for the picture.

### Array and `ArrayList` side by side

| | array `String[] a` | `ArrayList<String> list` |
|---|---|---|
| create | `new String[10]` (10 cells of `null`) | `new ArrayList<>()` (empty, size 0) |
| number of elements | `a.length` (a field, no `()`) | `list.size()` (a method) |
| read element i | `a[i]` | `list.get(i)` |
| change element i | `a[i] = x;` | `list.set(i, x);` |
| add at the end | impossible | `list.add(x);` |
| insert / remove in the middle | write the shifting loop yourself | `list.add(i, x);`, `list.remove(i);` |
| print | `[Ljava.lang.String;@1b6d3586` (useless) | `[a, b, c]` |
| outside the range | `ArrayIndexOutOfBoundsException` | `IndexOutOfBoundsException` |
| primitive elements | `int[]` works | only `ArrayList<Integer>` (section 4) |

And remember the third member of the family: a String has `s.length()` and `s.charAt(i)`. Array → field
`length`, String → method `length()`, list → method `size()`.

The size of a list changes **only** through methods such as `add` and `remove`. `set` replaces an element and never
changes the size, and `set` or `get` on an index that does not exist yet is an error, even if the capacity is
large:

```java
List<String> list = new ArrayList<>(100);  // capacity 100, but size 0!
list.set(0, "x");                          // IndexOutOfBoundsException: Index 0 out of bounds for length 0
list.add("x");                             // this is how a list grows
```

---

## 3. The methods, one group at a time

![Lecture picture for section 3: add/get/set, shifting, searching with equals, copies and read-only lists](../diagrams/11-lecture-03-methods.png)

Assume `List<String> names = new ArrayList<>(List.of("Eva", "Jan", "Ola"));` before each line.

### 3.1 The basics: `add`, `get`, `set`, `size`

| call | result | the list afterwards |
|---|---|---|
| `names.size()` | `3` | unchanged |
| `names.get(0)` | `"Eva"` | unchanged |
| `names.get(3)` | **`IndexOutOfBoundsException`** | (index 3 does not exist) |
| `names.add("Ivo")` | `true` | `[Eva, Jan, Ola, Ivo]` |
| `names.set(1, "Zoe")` | `"Jan"` (the **old** element) | `[Eva, Zoe, Ola]` |
| `names.isEmpty()` | `false` | unchanged |
| `names.clear()` | nothing | `[]` |

The classic loop over every element looks exactly like the array loop:

```java
for (int i = 0; i < names.size(); i++) {
    String name = names.get(i);
    // ... do something with name
}
```

### 3.2 Inserting and removing in the middle: `add(i, x)` and `remove(i)`

`add(index, x)` puts `x` **at** position `index` and moves every later element one place to the right.
`remove(index)` takes the element out and moves every later element one place to the left. The list does the
shifting for you, but it still happens: the indexes of the later elements change.

```
names.add(1, "Ivo");

before:  [0] Eva   [1] Jan   [2] Ola
after:   [0] Eva   [1] Ivo   [2] Jan   [3] Ola        Jan and Ola moved right: their indexes grew by 1

names.remove(2);         // returns "Jan", the removed element

before:  [0] Eva   [1] Ivo   [2] Jan   [3] Ola
after:   [0] Eva   [1] Ivo   [2] Ola                  Ola moved left: its index shrank by 1
```

`add(size(), x)` is allowed and is the same as `add(x)`. `add(size() + 1, x)` throws an exception: there would be a
hole. The changing indexes are the reason why removing inside a loop is tricky (section 5).

### 3.3 Searching: `contains`, `indexOf`, `lastIndexOf`, `remove(Object)`

| call | result |
|---|---|
| `names.contains("Jan")` | `true` |
| `names.indexOf("Ola")` | `2` (the first position where it is) |
| `names.indexOf("Max")` | `-1` (not there) |
| `names.lastIndexOf("Eva")` | `0` (searches from the end) |
| `names.remove("Jan")` | `true`, the list is now `[Eva, Ola]` (removes only the **first** occurrence) |
| `names.remove("Max")` | `false`, nothing changes |

All of these compare with **`equals`**, never with `==`. That is why
`names.contains(new String("Jan"))` is `true` although it is a different String object. For your own classes this
works only if the class has a proper `equals` method (section 7). Without it, `contains` looks for the very same
object.

They also have to look at the elements one by one, so on a long list they are slow (section 13).

### 3.4 Lists from other things, and other useful methods

```java
List<String> copy = new ArrayList<>(names);   // a NEW list with the same elements (the same arrows)
names.equals(copy)                            // true: the same elements in the same order (but copy != names)
copy.addAll(List.of("Ada", "Bob"));           // adds all elements of another collection at the end
names.equals(copy)                            // false now: copy has two more elements, names did not change
String text = names.toString();               // "[Eva, Jan, Ola]"
List<String> part = names.subList(1, 3);      // [Jan, Ola]: indexes 1 and 2, the end is NOT included
```

Two quick ways to write a list down, both with a catch:

```java
List<Integer> fixed = List.of(3, 1, 2);        // READ-ONLY: add, remove and set throw UnsupportedOperationException
List<String> view = Arrays.asList("a", "b");   // FIXED SIZE: set works, add and remove throw
List<Integer> mine = new ArrayList<>(List.of(3, 1, 2));   // the usual fix: copy into a real ArrayList
```

> `subList` is not a copy but a window into the original list: changing it changes the original. When you need a
> separate list, copy it: `new ArrayList<>(names.subList(1, 3))`.

---

## 4. Primitive values in a list: wrapper classes and autoboxing

![Lecture picture for section 4: int vs Integer, autoboxing, and the four traps](../diagrams/11-lecture-04-wrappers.png)

### 4.1 Wrapper classes

A list holds **arrows to objects**. An `int` is not an object, so `ArrayList<int>` is impossible. For every
primitive type Java has a **wrapper class** whose objects hold one value of that type:

| primitive | wrapper | primitive | wrapper |
|---|---|---|---|
| `int` | `Integer` | `long` | `Long` |
| `double` | `Double` | `float` | `Float` |
| `char` | `Character` | `boolean` | `Boolean` |
| `byte` | `Byte` | `short` | `Short` |

```java
Integer boxed = Integer.valueOf(2014);   // an object on the Heap holding 2014
int plain = boxed.intValue();            // the value taken back out
```

> The slides write `new Integer(2014)`. That still compiles, but it has been deprecated since Java 9 and is marked
> for removal, so IntelliJ crosses it out. Use `Integer.valueOf(2014)`, or simply let autoboxing do it.

### 4.2 Autoboxing and unboxing: the "secret shortcuts"

Java converts between `int` and `Integer` automatically:

```java
List<Integer> numbers = new ArrayList<>();
numbers.add(10);              // autoboxing: really numbers.add(Integer.valueOf(10))
int first = numbers.get(0);   // unboxing:   really numbers.get(0).intValue()
int twice = numbers.get(0) * 2;   // unboxing happens in arithmetic too
for (int n : numbers) { ... }     // and in a for-each with an int variable
```

This is convenient, but the boxes are still there, and four traps come from forgetting them.

### 4.3 Trap 1: a box can be empty (`null`)

A cell of `List<Integer>` holds an arrow, and an arrow can be `null`. Unboxing `null` crashes:

```java
List<Integer> numbers = new ArrayList<>();
numbers.add(null);            // allowed: the list stores an empty arrow
int x = numbers.get(0);       // NullPointerException: there is no box to take a value from
```

The same happens in `sum += numbers.get(i)` or in `for (int n : numbers)`. If a list may contain `null`, check
each element **before** you use it as a number: `if (numbers.get(i) != null) { ... }`.

### 4.4 Trap 2: `==` on two boxes compares arrows

```java
Integer a = 127, b = 127;
System.out.println(a == b);        // true
Integer c = 1000, d = 1000;
System.out.println(c == d);        // false!
System.out.println(c.equals(d));   // true
```

`==` on two **objects** asks "the same object?", exactly like with Strings. Why does 127 "work"? Java keeps one ready-made
box for each number from -128 to 127 and hands out that same box every time (`Integer.valueOf` caches them). 1000
gets a new box each time. So `==` passes every small test and fails with real data: the worst kind of bug.

```java
list.get(i) == list.get(j)        // WRONG: compares two Integer objects
list.get(i).equals(list.get(j))   // right
list.get(i) == 1000               // OK: one side is an int, so the box is unboxed and numbers are compared
```

Rule: if **both** sides are `Integer` (or `Double`, ...) use `equals`. `<`, `>`, `+`, `-` always unbox, so they are
fine.

### 4.5 Trap 3: `remove(int)` or `remove(Object)`?

`List` has two `remove` methods. With a list of Integers they collide:

```java
List<Integer> a = new ArrayList<>(List.of(10, 20, 1));
a.remove(1);                    // removes the element AT INDEX 1          → [10, 1]

List<Integer> b = new ArrayList<>(List.of(10, 20, 1));
b.remove(Integer.valueOf(1));   // removes the VALUE 1 (the first one)    → [10, 20]
```

With an `int` argument Java picks `remove(int index)`, because that fits without boxing. To remove a value you must
hand over an `Integer` object: `Integer.valueOf(x)` or `(Integer) x`. With `List<Integer> list = [7, 3, 7]`,
`list.remove(7)` does not remove the sevens, it throws `IndexOutOfBoundsException: Index 7 out of bounds for
length 3`.

(Only lists of Integers have this problem. For `List<String>`, `remove("x")` can only mean the value.)

### 4.6 Trap 4: `Integer` is not `int` in method signatures

`Arrays.asList(new int[]{1, 2})` is **not** a list of two Integers but a list with one element: the whole `int[]`.
Converting an `int[]` to a `List<Integer>` (or back) means writing the loop yourself, one element at a time.

---

## 5. Walking a list, and changing it while you walk

![Lecture picture for section 5: three ways to walk, and why removing while walking goes wrong](../diagrams/11-lecture-05-walking.png)

### 5.1 Three ways to walk

```java
// 1. with an index: you know where you are, and you can look at neighbours (i - 1, i + 1)
for (int i = 0; i < songs.size(); i++) {
    System.out.println(i + ": " + songs.get(i));
}

// 2. for-each: the shortest, when you only need the elements
for (Song song : songs) {
    System.out.println(song);
}

// 3. an iterator: what the for-each does secretly
Iterator<Song> it = songs.iterator();
while (it.hasNext()) {          // "is there another element?"
    Song song = it.next();      // "give it to me and move on"
    System.out.println(song);
}
```

An iterator works like a `Scanner`: `hasNext()` asks, `next()` takes. The for-each loop works for every collection
(lists, sets, the keys of a map) and for arrays. Which one when?

| you need | use |
|---|---|
| only the elements, one after another | for-each |
| the index (position, "first", neighbours, two lists at once) | index loop |
| to remove some elements while walking | an iterator with `it.remove()`, or an index loop **backwards** |

### 5.2 Removing while walking: what goes wrong

Say we want to remove every even number from a list.

**Attempt 1: for-each.**

```java
for (Integer n : numbers) {
    if (n % 2 == 0) {
        numbers.remove(n);       // ConcurrentModificationException
    }
}
```

The for-each uses an iterator, and the iterator notices that the list was changed behind its back (by
`numbers.remove`, not by itself). On its next step it throws `ConcurrentModificationException`. The slides say
it plainly: **while you iterate a collection, never add to it or remove from it, except through the iterator.**

(Sometimes there is no exception at all: if the removed element is the second to last, the loop just stops early and
never looks at the last element. That is even worse, because nothing tells you about the bug.)

**Attempt 2: an index loop from the front.**

```java
for (int i = 0; i < numbers.size(); i++) {
    if (numbers.get(i) % 2 == 0) {
        numbers.remove(i);       // no exception... but wrong
    }
}
```

Trace it with `[2, 4, 5]`:

| i | list before | `get(i)` | action | list after |
|---|---|---|---|---|
| 0 | `[2, 4, 5]` | 2 | even → remove index 0, the 4 moves to index 0 | `[4, 5]` |
| 1 | `[4, 5]` | 5 | odd → keep | `[4, 5]` |

Result `[4, 5]`: the 4 was never checked. Removing index `i` moves the next element **into** index `i`, and then
`i++` jumps over it. Every removed element hides its right neighbour. It passes tests where the even numbers are
never next to each other, and fails as soon as two are.

### 5.3 Three ways that work

1. **Walk backwards.** Let the index run from the last element down to 0. Removing at index `i` moves only the
   elements **after** `i`, and those were already checked. Nobody gets skipped. Trace `[2, 4, 5]` backwards yourself:
   i = 2 keeps the 5, i = 1 removes the 4, i = 0 removes the 2.
2. **Let the iterator remove.** Walk with an explicit `Iterator` and call `it.remove()`: it removes the element that
   the last `it.next()` returned, and the iterator knows about it, so nothing is skipped and nothing is thrown.
   (`it.remove()` may be called once per `next()`; calling it twice in a row throws `IllegalStateException`.)
3. **Don't change the list while walking it.** Either build a NEW list with only the elements you want to keep,
   or collect the ones to delete in a second collection during the walk and remove them **after** the loop
   (`numbers.removeAll(toDelete)`). This is the trick from the slides.

When a method must change **the given list** (it returns `void`), use 1 or 2. When it returns a new list anyway, 3 is
the simplest and also the fastest for long lists (each `remove(i)` on an `ArrayList` shifts everything after `i`).

Later you will meet `numbers.removeIf(n -> n % 2 == 0)`, which does all of this in one line. It needs *lambdas*
(the `->`), which come later in the course, so the exercises ask you to write the loop yourself.

---

## 6. Lists of objects: arrows, HAS-A and copies

![Lecture picture for section 6: arrows to objects, aliases and copies, HAS-A, a leaking getter](../diagrams/11-lecture-06-objects.png)

### 6.1 A list holds arrows

```java
List<Song> songs = new ArrayList<>();
Song rain = new Song("Rain", "Ana", 200);
songs.add(rain);
songs.add(rain);     // the same object twice: two arrows to ONE song
```

`songs.get(0)` and `songs.get(1)` are the same object (`==` is `true`). If a song could change, changing
`songs.get(0)` would also change `songs.get(1)`, because there is only one song. Topic 08 is all about this, and it
applies to lists as well: **a list holds arrows, the objects live elsewhere.**

Two variables can also point to the **same list**:

```java
List<Song> mine = songs;   // copies the arrow, not the list
mine.clear();              // songs is empty now too: it is the same list
```

### 6.2 IS-A and HAS-A

The lecture opens with two relationships between classes:

- **IS-A** (inheritance, `extends`): one class is a special kind of another. *Is a Circle a Shape?* Yes, so
  `class Circle extends Shape`. *Is a Library a Book?* No.
- **HAS-A** (composition, a field): an object keeps arrows to other objects. *Does a Library have Books?* Yes, so
  `Library` has a field `List<Book> books`. *Does a Shape have a Circle?* No.

A class that HAS a list is the typical PAZ1a exam task: the list is a **private field**, and the public methods of
the class (`add`, `totalLength`, `findBy...`, `removeAll...`) walk it.

```java
public class Course {
    private final List<String> students = new ArrayList<>();   // created once, together with the Course

    public void enrol(String name) {
        students.add(name);
    }

    public int count() {
        return students.size();
    }
}
```

`final` here means "this field always points to the same list". The list itself can still change (`add`, `remove`):
`final` protects the arrow, not the object.

### 6.3 Don't hand out your private list

```java
public List<String> getStudents() {
    return students;           // DANGEROUS
}
```

This getter returns the **arrow** to the private list. The caller can now do
`course.getStudents().clear()` and the course loses all its students, without the `Course` class being asked.
`private` protects the field (the arrow), not the list it points to. The fix is to return a **copy**: a new list with
the same elements (section 3.4 shows how to make one), so the caller can do whatever they like with their copy.

Such a copy is **shallow**: a new list, but the same element objects. That is fine when the elements never change
(Strings, Integers, or a class without setters such as `Song`). When they can change, a really independent copy
also copies every element (a **deep** copy, as in exercise 08).

---

## 7. `equals` and `hashCode`: when are two objects "the same"?

![Lecture picture for section 7: equals step by step, and how hashCode picks a bucket](../diagrams/11-lecture-07-equals-hashcode.png)

### 7.1 `equals` from `Object` is `==`

Every class inherits `equals` from `Object` (topic 09), and that version is simply:

```java
public boolean equals(Object o) {
    return this == o;          // "the same object?"
}
```

`String`, `Integer` and the lists **override** it to compare contents. Your own classes don't, until you write it.
And `contains`, `indexOf`, `remove(Object)`, sets and maps all rely on `equals`:

```java
List<Point> points = new ArrayList<>();
points.add(new Point(1, 2));
points.contains(new Point(1, 2));   // false without your own equals: a different object
```

### 7.2 Writing `equals`, step by step

Two points are equal when they have the same coordinates:

```java
public class Point {
    private final int x;
    private final int y;

    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public boolean equals(Object obj) {          // the parameter MUST be Object, not Point
        if (this == obj) {                       // 1. the same object: certainly equal
            return true;
        }
        if (!(obj instanceof Point)) {           // 2. null or another type: not equal (instanceof is false for null)
            return false;
        }
        Point other = (Point) obj;               // 3. now the cast is safe
        return x == other.x && y == other.y;     // 4. compare the fields that matter
    }
}
```

Watch out for:

- **The parameter type.** `public boolean equals(Point other)` does not override anything: it is a new method
  (an *overload*). `contains` calls `equals(Object)` and never finds yours. `@Override` makes the compiler check it.
- **Fields of object types** are compared with `equals` again: for a `String name` field, `name.equals(other.name)`,
  not `name == other.name` (strings lecture, section 3).
- **`null` and other types** must give `false`, never an exception.
- Step 2 with `instanceof` is what the slides use. They also note it is not perfect with inheritance (a subclass
  object could be "equal" to a superclass object but not the other way round). IntelliJ's generated version uses
  `getClass() != obj.getClass()` instead. Either is fine in this course.

Since Java 16, steps 2 and 3 can be one line: `if (!(obj instanceof Point other)) return false;` declares `other`
right in the test.

### 7.3 `hashCode` goes with `equals`

`HashSet` and `HashMap` don't compare a new element with every stored one: that would be slow. They first compute
`hashCode()`, a number like a fingerprint of the contents, and only compare with `equals` the few elements that have
the same fingerprint. So there is a rule:

> **If `a.equals(b)`, then `a.hashCode() == b.hashCode()`.** (Equal objects, equal fingerprints.)

The `hashCode` inherited from `Object` is based on the object itself, so two equal points would get different
fingerprints, and `HashSet` would never even ask your `equals`: **override `equals` → override `hashCode` too.**

```java
@Override
public int hashCode() {
    return 31 * x + y;           // built from the SAME fields that equals compares
}
```

The opposite direction is not required: different objects may share a fingerprint (there are only about four
billion `int` values). `return 0;` even keeps the rule, but then all elements land in the same place and a set gets
as slow as a list. For several fields, `java.util.Objects.hash(field1, field2, field3)` combines them for you.

The slides compare it to phone numbers: if the last three digits differ, the numbers are certainly different (quick
"no"). If they are the same, you still have to compare the whole numbers.

### 7.4 Let IntelliJ write them (after you understand them)

**Code → Generate… → equals() and hashCode()** writes both from the fields you tick. Always tick the same fields for
both. In exercise 11, write them yourself first, so you know what the generated code does.

---

## 8. `List`, `ArrayList`, `LinkedList`: interfaces

![Lecture picture for section 8: the List contract, ArrayList vs LinkedList in memory and in speed](../diagrams/11-lecture-08-list-linkedlist.png)

### 8.1 An interface is a contract

An **interface** is a named list of method headers without bodies: a promise of *what* an object can do, not *how*.
`List<E>` promises `add`, `get`, `set`, `remove`, `size`, `contains`, `isEmpty`, `clear`, ... A class that
`implements List` must provide all of them. A variable of type `List` can then point to an object of any class that
keeps that promise.

| | interface `List` | class `ArrayList` | class `LinkedList` |
|---|---|---|---|
| says | WHAT a list can do | HOW: an array inside | HOW: a chain of nodes (like topic 10) |
| `new ...` | impossible (no code inside) | `new ArrayList<>()` | `new LinkedList<>()` |

Other interfaces you already met without knowing: `AutoCloseable` (method `close`, implemented by `Scanner` and
`PrintWriter`, which is what makes *try-with-resources* work) and `Comparable` (method `compareTo`, implemented by
`String`).

### 8.2 Program to the interface

```java
public static int sum(ArrayList<Integer> numbers)   // works only for ArrayLists
public static int sum(List<Integer> numbers)        // works for ArrayList, LinkedList, List.of(...), ...
```

"Wherever you can, use the interface instead of the class" (the slides). The exercises follow this: their parameters
are `List<...>`, and only the line that creates a list says `new ArrayList<>()`.

### 8.3 `ArrayList` or `LinkedList`?

`LinkedList` is a doubly linked list: every element sits in its own node with arrows to the next and the previous
node, like the `Node` chains of topic 10. Same methods, very different speed:

| operation | `ArrayList` | `LinkedList` |
|---|---|---|
| `get(i)`, `set(i, x)` | instant | walks from the nearer end: slow in the middle |
| `add(x)` at the end | instant on average | instant |
| `add(0, x)`, `remove(0)` at the start | shifts everything: slow | instant |
| `contains`, `indexOf` | looks at every element | looks at every element |
| memory per element | one arrow | a whole node with three arrows |

Measured with 100 000 elements on a laptop:

| task | time |
|---|---|
| `add` at the end of an `ArrayList`, 100 000 times | about 2 ms |
| `add(0, x)` at the start of an `ArrayList`, 100 000 times | about 800 ms |
| `for (i …) get(i)` over an `ArrayList` | about 2 ms |
| `for (i …) get(i)` over a `LinkedList` | **about 5 800 ms** |
| for-each over the same `LinkedList` | about 5 ms |

The lesson of the last two lines: **never walk a `LinkedList` with `get(i)`**; use for-each or an iterator. In
practice `ArrayList` is the right choice almost always. Pick `LinkedList` only when you mostly add and remove at the
start. (The slides' table simplifies "add at the end" of an `ArrayList` to slow. It is slow only in the rare round
when the inner array must grow, and on average it is instant.)

---

## 9. Sets and maps

![Lecture picture for sections 9-10: sets, maps, a frequency table, the family tree, Collections](../diagrams/11-lecture-09-sets-maps.png)

The rest of lecture 11 introduces two more kinds of collections. The exercises use them only a little (`HashSet`
in a test, `HashMap` in `songsPerArtist`), but you should know what they are for.

### 9.1 `Set<E>`: no duplicates, no positions

A **set** is a group of elements where **each element is there at most once** and there are **no indexes**.

```java
Set<String> tags = new HashSet<>();
tags.add("rock");
tags.add("jazz");
boolean added = tags.add("rock");   // false: already there, nothing changes
tags.size();                        // 2
tags.contains("jazz");              // true, and FAST even for a million elements
tags.remove("jazz");
// tags.get(0)  does not exist: a set has no positions. Walk it with for-each.
for (String tag : tags) {
    System.out.println(tag);
}
```

| class | order when you walk it | requirement |
|---|---|---|
| `HashSet` | no particular order (it may look random) | `equals` + `hashCode` |
| `LinkedHashSet` | the order of adding | `equals` + `hashCode` |
| `TreeSet` | sorted (smallest first) | the elements must be comparable (`Comparable`, like `String` and `Integer`) |

A typical use: "how many **different** values are there?" → `new HashSet<>(list).size()`.

The slides end with a puzzle: does this print `true`?

```java
Set<Point> points = new HashSet<>();
points.add(new Point(1, 2));
System.out.println(points.contains(new Point(1, 2)));
```

Only if `Point` has **both** `equals` and `hashCode`. With only `equals`, the two points get different fingerprints
and the set never compares them (section 7.3).

### 9.2 `Map<K, V>`: a table of key → value

A **map** stores pairs: each **key** (no duplicates) has exactly one **value**. Think of a dictionary
(word → translation), a phone book (name → number), or a table with two columns.

```java
Map<String, Integer> stock = new HashMap<>();
stock.put("apple", 5);          // new key
stock.put("pear", 2);
stock.put("apple", 7);          // the key exists: the value is REPLACED (returns the old value 5)
stock.get("apple");             // 7
stock.get("kiwi");              // null: no such key!
stock.getOrDefault("kiwi", 0);  // 0
stock.containsKey("pear");      // true
stock.remove("pear");
stock.size();                   // 1
System.out.println(stock);      // {apple=7}
```

Walking a map, through its keys or through its pairs:

```java
for (String fruit : stock.keySet()) {
    System.out.println(fruit + ": " + stock.get(fruit));
}
for (Map.Entry<String, Integer> pair : stock.entrySet()) {
    System.out.println(pair.getKey() + ": " + pair.getValue());
}
```

**The trap of `get`:** for a missing key `get` returns `null`, and `stock.get("kiwi") + 1` unboxes that `null`:
`NullPointerException` (section 4.3). Ask `containsKey` first, or use `getOrDefault`.

A **frequency table** counts how often something occurs. Example: how many times each letter occurs in a word.

```java
Map<Character, Integer> counts = new TreeMap<>();
for (char c : "banana".toCharArray()) {
    counts.put(c, counts.getOrDefault(c, 0) + 1);   // the old count (0 the first time) plus one
}
System.out.println(counts);   // {a=3, b=1, n=2}
```

| class | order of the keys | requirement |
|---|---|---|
| `HashMap` | no particular order | keys need `equals` + `hashCode` |
| `LinkedHashMap` | the order of first `put` | keys need `equals` + `hashCode` |
| `TreeMap` | sorted keys | keys must be comparable |

Compare this with the counting array `int[26]` from the strings lecture (section 8.3): a map does the same job for
keys that are not small numbers, such as words or artists.

### 9.3 The whole family

```
              Collection<E>                       Map<K, V>
             /            \                      /    |     \
         List<E>         Set<E>            HashMap TreeMap LinkedHashMap
        /      \        /   |    \
 ArrayList LinkedList HashSet TreeSet LinkedHashSet
```

Interfaces on top, the classes that implement them below. `Collection` is the most general "group of elements"; every
collection has `size`, `isEmpty`, `contains`, `add`, `remove` and works in a for-each. A `Map` is not a `Collection`
(it holds pairs), but its `keySet()` and `values()` are.

---

## 10. Ready-made algorithms: `Collections`

Just as `Math` collects mathematical functions, the class `java.util.Collections` collects algorithms for lists (and
`java.util.Arrays` for arrays):

```java
List<Integer> numbers = new ArrayList<>(List.of(5, 3, 9, 3));
Collections.sort(numbers);                 // [3, 3, 5, 9]   (Strings: upper case before lower case)
Collections.reverse(numbers);              // [9, 5, 3, 3]
Collections.shuffle(numbers);              // random order
int smallest = Collections.min(numbers);   // 3
int largest = Collections.max(numbers);    // 9
int threes = Collections.frequency(numbers, 3);   // 2 (uses equals)
Collections.swap(numbers, 0, 1);           // exchanges the elements at indexes 0 and 1
```

The take-home message of the lecture: almost everything a normal programmer needs is already in Java, cleverly
implemented. In the exercises you still write some of it yourself, because that is how you learn what these methods
cost and why they work.

---

## 11. Problem-solving patterns, with worked examples

![Lecture picture for section 11: the problem-solving patterns, each traced on its example](../diagrams/11-lecture-11-patterns.png)

Almost every list task is built from a handful of patterns. Each one below is shown with a complete, worked example.
**None of these examples is an exercise**, but every exercise uses one or more of the patterns, so make sure you
understand each example line by line, then trace it on paper with a short input.

### 11.1 Accumulate: walk once, keep a running result

*Example: the average temperature, or 0 for an empty list.*

```java
static double average(List<Double> temperatures) {
    if (temperatures.isEmpty()) {
        return 0;                          // no division by zero
    }
    double sum = 0;
    for (double t : temperatures) {        // unboxing: each Double becomes a double
        sum += t;
    }
    return sum / temperatures.size();
}
// average(List.of(18.0, 21.5, 19.0)) == 19.5
```

### 11.2 Filter: build a new list from the elements you want

*Example: the days that were warmer than a limit, in their original order.*

```java
static List<Double> warmerThan(List<Double> temperatures, double limit) {
    List<Double> result = new ArrayList<>();   // start empty
    for (double t : temperatures) {
        if (t > limit) {
            result.add(t);                     // keep the ones that pass
        }
    }
    return result;                             // the original list is untouched
}
```

The input list never changes, and the method returns a new list even when nothing (or everything) passes.

### 11.3 The best so far

*Example: the shortest name (the first one if several are equally short), or `null` for an empty list.*

```java
static String shortestName(List<String> names) {
    String best = null;                                     // "nothing seen yet"
    for (String name : names) {
        if (best == null || name.length() < best.length()) {
            best = name;                                    // strictly shorter: ties keep the earlier one
        }
    }
    return best;
}
```

Start with "nothing yet" (`null` or the first element), not with a made-up value such as `0`: it would be wrong for
lists of negative numbers. `<` versus `<=` decides whether ties keep the first or the last candidate. When you need
the **index** of the best element instead, keep an `int bestIndex` and compare with `list.get(bestIndex)`.

### 11.4 Two lists side by side

*Example: labels "name: score" for the positions that both lists have.*

```java
static List<String> labels(List<String> names, List<Integer> scores) {
    List<String> result = new ArrayList<>();
    int common = Math.min(names.size(), scores.size());   // only the indexes that exist in BOTH lists
    for (int i = 0; i < common; i++) {
        result.add(names.get(i) + ": " + scores.get(i));
    }
    return result;
}
// labels(List.of("Ann", "Ben", "Cid"), List.of(7, 9)) == [Ann: 7, Ben: 9]
```

Two lists at once need the index loop: a for-each walks only one list.

### 11.5 Search, then act

*Example: give the first student with the given name a new grade. Return whether someone was found.*

```java
static boolean regrade(List<Student> students, String name, int grade) {
    for (Student s : students) {
        if (s.getName().equals(name)) {
            s.setGrade(grade);
            return true;          // found: stop right here
        }
    }
    return false;                 // only after the WHOLE list: nobody found
}
```

The classic bug is an `else { return false; }` inside the loop: then only the first element is ever checked.

### 11.6 Change in place, carefully

When a method must change the list it was given, decide first whether the change moves elements:

| change | moves the others? | safe in a normal loop? |
|---|---|---|
| `set(i, x)`, or changing the object at `get(i)` | no | yes |
| `remove(i)` / `remove(x)` | everything after it moves left | no: walk backwards or use `it.remove()` (section 5.3) |
| `add(i, x)` | everything from `i` on moves right | no: find the place first, insert once, then stop |

Swapping two neighbours is a `set` job: remember one element in a variable, then two `set` calls (or
`Collections.swap`). Inserting at a place you search for is "find the index first, then one `add(index, x)`".

### 11.7 Count with a map

*Example: how many words of each length are in a sentence.*

```java
static Map<Integer, Integer> wordsPerLength(String sentence) {
    Map<Integer, Integer> counts = new TreeMap<>();      // sorted by length
    for (String word : sentence.trim().split("\\s+")) {
        if (!word.isEmpty()) {
            int length = word.length();
            if (counts.containsKey(length)) {
                counts.put(length, counts.get(length) + 1);
            } else {
                counts.put(length, 1);                   // first word of this length
            }
        }
    }
    return counts;
}
// wordsPerLength("to be or not to be") == {2=5, 3=1}
```

`containsKey`/`put` and `getOrDefault` (section 9.2) are two ways to say the same thing.

### Which pattern do I need?

| the task says | pattern |
|---|---|
| "how many", "the sum", "the total", "the average" | 11.1 accumulate |
| "return a new list with the ... ones" | 11.2 filter |
| "the largest / shortest / first best" | 11.3 best so far |
| "at the same position in both lists" | 11.4 two lists side by side |
| "find the ... and ...", "is there a ...?" | 11.5 search, then act |
| "remove every ...", "insert at the right place", "move up" | 11.6 change in place |
| "for every X, how many ...", "group by" | 11.7 count with a map |
| "only once", "how many different" | `contains` on the result list, or a `Set` |

---

## 12. Common mistakes

| symptom | cause | fix |
|---|---|---|
| `cannot find symbol: class ArrayList` | missing import | `import java.util.ArrayList;` (and `java.util.List`) |
| `unexpected type: required reference, found int` | `ArrayList<int>` | `ArrayList<Integer>` |
| `cannot find symbol: length` | `list.length` / `list.length()` | `list.size()` |
| `IndexOutOfBoundsException: Index 0 out of bounds for length 0` | `set`/`get` on a new list, even `new ArrayList<>(100)` | `add` first: capacity is not size |
| `NullPointerException` in a sum or a for-each | unboxing a `null` element | check `!= null` before using it as a number |
| `NullPointerException` on `map.get(k) + 1` | the key is not in the map yet | `containsKey` first or `getOrDefault(k, 0)` |
| equal numbers are not "equal" (only above 127) | `==` on two `Integer` objects | `a.equals(b)` |
| `remove(5)` removed the wrong element or threw | `remove(int index)` was chosen | `remove(Integer.valueOf(5))` |
| `ConcurrentModificationException` | `list.remove`/`add` inside a for-each over the same list | iterator + `it.remove()`, a backwards loop, or a new list |
| some elements were not removed | forward index loop + `remove(i)` skips the next element | walk backwards |
| `UnsupportedOperationException` on `add` | the list came from `List.of` or `Arrays.asList` | `new ArrayList<>(List.of(...))` |
| `contains` / `indexOf` / `remove(x)` never find your object | your class has no `equals` | write `equals(Object)` (section 7) |
| `HashSet` keeps "equal" duplicates, `HashMap` loses keys | `equals` without `hashCode` | write `hashCode` from the same fields |
| `equals` is never called | declared as `equals(Point other)` | the parameter must be `Object`; use `@Override` |
| a private list changed from outside | a getter returned the field itself | return a copy |
| two lists change together | `List<X> b = a;` copies the arrow | `new ArrayList<>(a)` |
| a search returns `false` although the element is there | `else return false;` inside the loop | return `false` only after the loop |
| very slow for long lists | `get(i)` on a `LinkedList`, or `contains` in a loop over a big list | for-each / iterator; a `HashSet` for lookups |

---

## 13. Cheat sheet: speed of the common operations

n is the number of elements.

| operation | `ArrayList` | `LinkedList` | `HashSet` / `HashMap` | `TreeSet` / `TreeMap` |
|---|---|---|---|---|
| `size()`, `isEmpty()` | instant | instant | instant | instant |
| `get(i)`, `set(i, x)` | instant (O(1)) | O(n) | (no indexes) | (no indexes) |
| `add(x)` at the end | O(1) on average | O(1) | `add`/`put`: O(1) on average | O(log n) |
| `add(0, x)`, `remove(0)` | O(n) | O(1) | (no positions) | (no positions) |
| `add(i, x)`, `remove(i)` | O(n - i) shifting | O(n) to walk there | | |
| `contains(x)`, `indexOf(x)`, `remove(x)` | O(n) | O(n) | O(1) on average | O(log n) |
| walk everything (for-each) | O(n) | O(n) | O(n) | O(n), sorted |
| `new ArrayList<>(other)`, `addAll` | O(n) | O(n) | O(n) | O(n log n) |

Measured with 100 000 elements: 100 000 `contains` calls on an `ArrayList` took about 6 seconds, the same calls on a
`HashSet` about 2 milliseconds. Removing half the elements of an `ArrayList` one by one (walking backwards) took
about 170 ms, while building a new list with only the other half took a few milliseconds.

---

## 14. Check yourself

Answer on paper first, then check with the answers (and with IntelliJ when you disagree).

1. What does this print?
   ```java
   List<String> list = new ArrayList<>();
   list.add("a"); list.add("b"); list.add(1, "c");
   System.out.println(list + " " + list.size());
   ```
2. `List<String> list = new ArrayList<>(10);` What is `list.size()`? What happens on `list.set(0, "x")`?
3. Why does `ArrayList<int>` not compile? What do you write instead?
4. `List<Integer> nums = new ArrayList<>(List.of(5, 1, 7));` What is `nums` after `nums.remove(1)`? And after
   `nums.remove(Integer.valueOf(1))` (starting again from `[5, 1, 7]`)?
5. `Integer a = 100, b = 100, c = 500, d = 500;` What are `a == b`, `c == d` and `c.equals(d)`? Why?
6. `List<Integer> nums = Arrays.asList(1, null, 3);` What happens in `int sum = 0; for (int n : nums) sum += n;`?
7. You remove every element equal to `"x"` from `["x", "x", "y"]` with a forward index loop and `remove(i)`. What
   is left? Why?
8. What does a for-each loop throw when you call `list.remove(...)` inside it? Name two ways to remove safely.
9. `List<String> a = new ArrayList<>(List.of("p")); List<String> b = a; b.add("q");` What is `a`? And with
   `List<String> b = new ArrayList<>(a);` instead?
10. A class `Book` has no `equals`. `books.contains(new Book("Dune"))` is `false` although the list holds a book
    "Dune". Why? What must you write, and what else must you write to put books into a `HashSet`?
11. Why is `public boolean equals(Book other)` a bug?
12. Which is faster for `get(50_000)`: an `ArrayList` or a `LinkedList`? And for `add(0, x)`?
13. `Map<String, Integer> m = new HashMap<>();` What does `m.get("x")` return? What does `m.put("x", m.get("x") + 1)`
    do?
14. What is the difference between a `List` and a `Set`? Give a task where each one is the better choice.
15. A getter `public List<Song> getSongs() { return songs; }`. What can a caller do that the class cannot prevent?

<details><summary>Answers</summary>

1. `[a, c, b] 3`. `add(1, "c")` inserts at index 1 and moves `"b"` to index 2.
2. `0`: 10 is only the capacity. `set(0, "x")` throws `IndexOutOfBoundsException` (index 0 out of bounds for
   length 0). Use `add`.
3. Only classes (reference types) may go between `<` and `>`. `int` is primitive: use the wrapper class,
   `ArrayList<Integer>`.
4. `[5, 7]`: with an `int` argument, `remove(int index)` removes index 1. With `Integer.valueOf(1)` it removes the
   value 1, which here also gives `[5, 7]`. Try `[5, 7, 1]` to see the difference: `remove(1)` gives `[5, 1]`, the
   value version `[5, 7]`.
5. `true`, `false`, `true`. `==` on two Integer objects compares arrows. Boxes for -128 … 127 are shared (cached),
   so 100 happens to be the same object; 500 is two different objects. `equals` compares the numbers.
6. `NullPointerException` in the second round: `for (int n : nums)` unboxes every element, and the `null` cannot be
   unboxed.
7. `["x", "y"]`. Removing index 0 moves the second `"x"` to index 0, then `i++` goes to index 1 (`"y"`), and the
   second `"x"` is never checked.
8. `ConcurrentModificationException`. Safe ways: walk with an `Iterator` and call `it.remove()`; walk with an index
   from the end to the start; or collect what should go and remove it after the loop (or build a new list).
9. `[p, q]`: `b = a` copies the arrow, so `a` and `b` are the same list. With the copy, `a` stays `[p]` and only `b`
   is `[p, q]`.
10. `contains` uses `equals`, and without your own `equals` the version from `Object` compares arrows: a new book is
    a different object. Write `equals(Object)` comparing the title (and whatever makes two books equal). For a
    `HashSet` (or as a `HashMap` key), also `hashCode` built from the same fields.
11. It does not override `equals(Object)`, it adds a second method. `contains`, `indexOf`, sets and maps call
    `equals(Object)`, so they still use `==`. `@Override` would have made it a compile error.
12. `ArrayList` for `get` (it jumps straight to the cell; the `LinkedList` walks about 50 000 nodes). `LinkedList` for
    `add(0, x)` (it just links a new node; the `ArrayList` moves every element one place right).
13. `null` (no such key). The `put` line throws `NullPointerException`, because `null + 1` unboxes `null`. Use
    `m.getOrDefault("x", 0) + 1`.
14. A list keeps order and positions and allows duplicates (a playlist, where order matters and a song may repeat).
    A set has no positions and no duplicates, and `contains` is fast (the set of different artists, or "have I seen
    this already?").
15. Change the private list: `getSongs().clear()`, `add`, `remove`, all behind the class's back. Return a copy
    instead.
</details>

---

## 15. Going further

Optional challenges for when exercise 11 is green. No tests: make up your own examples and check them.

1. **Write your own `ArrayList`.** A class `IntList` with a private `int[] data` and `int size`, and the methods
   `add(int)`, `get(int)`, `set(int, int)`, `size()`, `add(int index, int value)` and `removeAt(int index)`. When
   `data` is full, make a new array twice as long and copy. Then add 1 000 000 numbers and count how many times you
   copied.
2. **Measure it.** Repeat the measurements of section 8.3 on your computer: `add(0, x)` on an `ArrayList` versus a
   `LinkedList`, and `get(i)` in a loop on both, for 10 000, 100 000 and 200 000 elements. How does the time grow
   when n doubles?
3. **Word statistics.** Read a text file with a `Scanner`, count every word (ignoring case) in a
   `Map<String, Integer>`, and print the ten most common words. (Hint: copy the entries into a list and sort it.)
4. **Merge two sorted lists** into one sorted list in a single walk, without `Collections.sort`. This is the heart of
   *merge sort*.
5. **A list of lists.** Group a list of words by their first letter into a `Map<Character, List<String>>`. What do
   you have to do the first time a letter appears?
6. **Lambdas preview.** Look up `removeIf`, `list.sort(Comparator.comparing(Song::getSeconds))` and `forEach`. Solve
   one exercise method with them, then compare it with your loop version.

---

**Next step:** do recap 11 (`ListBasics`), then exercise 11 (`Playlist` + `Song`). The
[ArrayList guide](../diagrams/topic-11-lists-guide.md) walks you through every method with hints, without giving
away the code.
