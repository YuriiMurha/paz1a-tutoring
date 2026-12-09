# Diagrams

One picture per topic, showing what Java actually does in memory. Start with **00** (the map), then read each
diagram before or while you work on its exercises. Click an image to open it in full size.

Stuck on an exercise? Every topic has a **step-by-step guide** (last column below): pictures, steps,
hints and common mistakes for every method, without giving away the code.

Every diagram uses the same colours:
**blue** = Stack (method frames, local variables), **violet** = Heap (objects, arrays) and the arrows into it,
**gray** = Java code, **orange** = a question / condition or a copied value, **green** = true / valid,
**red** = false / error, **teal** = a return value, **yellow hand-drawn notes** = explanations.

| # | Diagram | Practise with | Step-by-step guide |
|---|---------|---------------|--------------------|
| 00 | [Java learning map](#00--java-learning-map) | | |
| 01 | [Variables & primitive types](#01--variables-primitive-types--memory) | recap `BasicExpressions` | [topic 01 guide](topic-01-guide.md) |
| 02 | [Conditions & short-circuit](#02--conditions--short-circuit) | recap `Conditionals` | [topic 02 guide](topic-02-guide.md) |
| 03 | [Loops](#03--loops) | recap `LoopPractice` | [topic 03 guide](topic-03-guide.md) |
| 04 | [Methods & the call stack](#04--methods--the-call-stack) | recap `MethodDecomposition` | [topic 04 guide](topic-04-guide.md) |
| 05 | [Arrays](#05--arrays) | recap `ArrayBasics`, `ArrayChallenges`; `ArrayStats` | [topic 05 guide](topic-05-guide.md) |
| 06 | [2D arrays](#06--2d-arrays) | recap `GridBasics`; `MatrixOps` | [topic 06 guide](topic-06-guide.md) |
| 07 | [Classes, objects & encapsulation](#07--classes-objects--encapsulation) | recap `Rectangle`; `BankAccount` | [topic 07 guide](topic-07-guide.md) |
| 08 | [Pass-by-value & references](#08--pass-by-value--references) | recap `Point`, `PointTools`; `Player`, `TeamRoster` | [topic 08 guide](topic-08-guide.md) |
| 09 | [Inheritance & dynamic dispatch](#09--inheritance--dynamic-dispatch) | recap shapes; smart home | [topic 09 guide](topic-09-guide.md) |
| 10 | [Recursion & linked structures](#10--recursion--linked-structures) | recap `RecursionBasics`; `RecursiveUtils` | [topic 10 guide](topic-10-guide.md) |
| 11 | [Strings](#11--strings) | recap `StringBasics`; `StringPuzzles` | [topic 11 guide](topic-11-guide.md) + [lecture](../lectures/topic-11-strings.md) |
| 11 | [ArrayList & collections](#11--arraylist--collections) | recap `ListBasics`; `Song`, `Playlist` | [ArrayList guide](topic-11-lists-guide.md) + [lecture](../lectures/topic-11-arraylist.md) |

(Before the `;` = recap exercise, after it = main exercise.)

**How to study with them:** cover the right half of a diagram and predict the result before you read the notes.
Trace with a finger, one arrow at a time. Then answer the questions under the diagram, and only then open the answers.

---

## 00 · Java learning map
![Java learning map](00-roadmap.png)

## 01 · Variables, primitive types & memory
![Variables, primitive types and memory](01-variables-primitives.png)

**Check yourself**
1. What does `System.out.println(7 / 2);` print? And `7 / 2.0`?
2. `double d = 1 / 4;` What is in `d`?
3. What is `7 % 3`?

<details><summary>Answers</summary>

1. `3` (int ÷ int cuts the fraction off), then `3.5`.
2. `0.0`: `1 / 4` is computed as int first (`0`), only then widened.
3. `1`, the remainder that integer division threw away.
</details>

## 02 · Conditions & short-circuit
![Conditions and short-circuit evaluation](02-conditions-short-circuit.png)

**Check yourself**
1. What do `describeTemperature(20)` and `describeTemperature(-5)` return?
2. With `user = null`, does `if (user != null || user.isActive())` crash?

<details><summary>Answers</summary>

1. `"warm"` (20 >= 20 is true, so the boundary belongs to "warm"), and `"freezing"` (no test is true, so the `else` runs).
2. Yes. `false || …` does NOT know the answer yet, so `user.isActive()` runs on `null` → NullPointerException.
</details>

## 03 · Loops
![The four phases of a for loop and nested loops](03-loops.png)

**Check yourself**
1. How many times does the body of `for (int i = 5; i < 3; i++)` run?
2. What does `for (int i = 0; i <= 3; i++) System.out.print(i);` print?
3. An outer loop of 4 rounds with an inner loop of 5 rounds: how many times does the inner body run?

<details><summary>Answers</summary>

1. 0 times: the condition is checked first and is false right away.
2. `0123`: `<=` includes 3.
3. 4 × 5 = 20.
</details>

## 04 · Methods & the call stack
![Methods and the call stack](04-call-stack.png)

**Check yourself**
1. If `totalSeconds` did `minutes = 0;`, what would `m` in `main` be?
2. While `minutesToSeconds` runs, how many frames are on the stack?

<details><summary>Answers</summary>

1. Still `2`: `minutes` is a copy.
2. Three: `main`, `totalSeconds`, `minutesToSeconds`.
</details>

## 05 · Arrays
![Arrays in memory and index bounds](05-arrays.png)

**Check yourself**
1. `int[] a = new int[5];` What is `a.length` and the last valid index?
2. `boolean[] b = new boolean[2];` What is `b[1]`?
3. `int[] x = {1, 2, 3}; int[] y = x; y[0] = 99;` What is `x[0]`?

<details><summary>Answers</summary>

1. `5`, and index `4`.
2. `false` (the default value).
3. `99`: `y = x` copies the arrow, so both variables point at the SAME array (see diagram 08).
</details>

## 06 · 2D arrays
![2D arrays as arrays of arrays](06-2d-arrays.png)

**Check yourself**
1. `int[][] m = new int[4][7];` What are `m.length` and `m[0].length`?
2. With the nested loop from section B, is `m[0][1]` or `m[1][0]` visited first?

<details><summary>Answers</summary>

1. `4` rows, `7` cells per row.
2. `m[0][1]`: the whole row 0 is finished before row 1 starts.
</details>

## 07 · Classes, objects & encapsulation
![Classes, objects and encapsulation](07-classes-objects.png)

**Check yourself**
1. Why does `student1.age = 30;` not compile in `main`?
2. After `student1.setAge(-3);` what is the age?
3. `Student a = new Student("X", 1); Student b = a;` How many Student objects exist?

<details><summary>Answers</summary>

1. `age` is `private`: only code inside `Student` may touch it.
2. Unchanged: the check `if (age > 0)` refuses it.
3. One. `b = a` copies the arrow, not the object.
</details>

## 08 · Pass-by-value & references
![Pass-by-value for primitives and references](08-pass-by-value.png)

**Check yourself**
1. `static void inc(int n) { n++; }` After `int k = 1; inc(k);` what is `k`?
2. `static void rename(Person q) { q.setName("Bob"); }` After `rename(p);` what is `p.getName()`?
3. Does `static void swap(Person a, Person b) { Person t = a; a = b; b = t; }` swap the caller's variables?

<details><summary>Answers</summary>

1. `1`: `n` was a copy.
2. `"Bob"`: `q` holds a copy of the address, so it changes the same object.
3. No. It only swaps the method's own copies of the arrows.
</details>

## 09 · Inheritance & dynamic dispatch
![Inheritance, overriding and dynamic dispatch](09-inheritance-dispatch.png)

**Check yourself**
1. `Animal a = new Cat("Tom");` What does `a.speak()` return?
2. Only `Dog` has a `fetch()` method. Does `Animal a = new Dog("Rex"); a.fetch();` compile?
3. Can you write `new Animal("X")`?

<details><summary>Answers</summary>

1. `"Meow!"`: the real object is a Cat, so its version runs.
2. No. The declared type `Animal` decides what you may call, and Animal has no `fetch()`.
3. No, `Animal` is abstract.
</details>

## 10 · Recursion & linked structures
![Recursion on the call stack and a linked list](10-recursion-linked.png)

**Check yourself**
1. What does `countdown(1)` return? How many `countdown` frames are on the stack at the deepest point of `countdown(4)`?
2. What happens if you delete the base case?
3. A list has a single node with `data = 5`. What does `printReverse` print?

<details><summary>Answers</summary>

1. `"1 Go!"`, and 5 frames: `countdown(4)` down to `countdown(0)`.
2. The calls never stop (n goes 0, -1, -2, …) → `StackOverflowError`.
3. `5 `: first `printReverse(null)` prints nothing, then the node prints itself.
</details>

## 11 · Strings
![Strings: the pool, immutability, positions and chars as numbers](11-strings.png)

The [strings lecture](../lectures/topic-11-strings.md) explains everything in this picture in depth.

**Check yourself**
1. `String x = "ok"; String y = x.toUpperCase();` What are `x` and `y` now? How many String objects are there?
2. With `a` and `c` from section A, what do `a == c` and `a.equals(c)` give? Which one should you use?
3. What is `"HELLO, WORLD".substring(0, 5)`, and how many characters does it have?
4. What is `'9' - '0'`? And what does `System.out.println('a' + 'b');` print?

<details><summary>Answers</summary>

1. `x` is still `"ok"`, `y` is `"OK"`: two objects. `toUpperCase` never changes `x`, it returns a new String.
2. `false` (two different objects) and `true` (the same characters). Use `equals` for Strings.
3. `"HELLO"`: indexes 0 to 4, because 5 is not included. 5 - 0 = 5 characters.
4. `9`. It prints `195`: two chars add up as numbers (97 + 98) before anything is printed.
</details>

## 11 · ArrayList & collections
![ArrayList: size and capacity, shifting, autoboxing traps, removing while walking, List / Set / Map](11-arraylist.png)

The [ArrayList lecture](../lectures/topic-11-arraylist.md) explains everything in this picture in depth, plus
`LinkedList`, interfaces, `equals`/`hashCode` and the `Collections` algorithms.

**Lecture pictures**, one per lecture section (each also opens its section in the lecture):
[§1-2 from array to ArrayList](11-lecture-01-array-to-arraylist.png) ·
[§3 the methods](11-lecture-03-methods.png) ·
[§4 wrappers and autoboxing](11-lecture-04-wrappers.png) ·
[§5 walking a list](11-lecture-05-walking.png) ·
[§6 lists of objects](11-lecture-06-objects.png) ·
[§7 equals and hashCode](11-lecture-07-equals-hashcode.png) ·
[§8 List, ArrayList, LinkedList](11-lecture-08-list-linkedlist.png) ·
[§9-10 sets, maps, Collections](11-lecture-09-sets-maps.png) ·
[§11 problem-solving patterns](11-lecture-11-patterns.png)

**Check yourself**
1. In section A the inner array has 5 cells. Why is `nums.size()` 3, and why does `nums.get(3)` throw although
   cell `[3]` exists?
2. In section B, at which index is `"Cy"` right after `names.add(1, "Zoe")`? What does `names.remove(1)` return?
3. In section C, `nums` is `[10, 20, 1]`. What do `nums.remove(1)` and `nums.remove(Integer.valueOf(1))` remove?
   Why is `a == b` true for 127 but `c == d` false for 1000?
4. In section D the forward loop leaves `[4, 5]`. Why is the 4 never checked? Name two loops that get it right.
5. In section E, what does `set.add("b")` return, and how do you look at every element of a set without `get(i)`?
   What happens on `m.get('z') + 1`?

<details><summary>Answers</summary>

1. `size` counts only the cells in use (the elements you added); the two free cells are room to grow. `get(3)` asks
   for a 4th element, which the list does not have → `IndexOutOfBoundsException`.
2. At index 3: inserting at 1 moved `"Bo"` and `"Cy"` one place right. `remove(1)` returns `"Zoe"`, the removed element.
3. `remove(1)` with an int removes **index** 1 (the 20) → `[10, 1]`. `remove(Integer.valueOf(1))` removes the
   **value** 1 → `[10, 20]`. Java keeps one shared `Integer` per value from -128 to 127, so `a` and `b` point to the
   same box; 1000 gets two different boxes, and `==` compares arrows. Use `equals`.
4. Removing index 0 moved the 4 into index 0, then `i++` jumped to index 1. Walk **backwards** (from the last index
   to 0), or walk with an **`Iterator`** and call `it.remove()`. (Or collect first, remove after the loop.)
5. `false`: `"b"` is already in the set, nothing changes. Walk a set with a for-each loop. `m.get('z')` is `null`
   (no such key), and `null + 1` unboxes `null` → `NullPointerException`.
</details>
