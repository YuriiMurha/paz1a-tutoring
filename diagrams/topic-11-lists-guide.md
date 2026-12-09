# Topic 11 · ArrayList: step-by-step guide

This guide walks you through **recap 11 part 2 (`ListBasics`)** and **exercise 11 part 2 (`Playlist` + `Song`)**.
It gives you pictures, steps and hints, **not finished code**: you still write every method yourself. The ideas
behind every hint are explained in the [ArrayList lecture](../lectures/topic-11-arraylist.md); the section numbers
below (like *lecture 4.5*) point into it.

**How to use it:** do one method at a time. Look at its card in the picture, follow the steps, write the code, then
run that method's tests. Only when they are green, move on.

## Before you start: six facts

1. A list's elements sit at indexes `0` to `list.size() - 1`, like array cells. Read with `list.get(i)`, replace
   with `list.set(i, x)`, grow with `list.add(x)`. The size changes **only** through `add` and `remove`.
   (See [diagram 11 · ArrayList](README.md#11--arraylist--collections) for the picture.)
2. A list holds **arrows to objects**. A `List<Integer>` holds `Integer` boxes, not `int`s: Java packs and unpacks
   them for you (autoboxing), but a box can be `null`, and `==` on two boxes compares arrows (lecture 4).
3. `contains`, `indexOf` and `remove(x)` compare with **`equals`**. For Strings and Integers that just works; for your
   own class (`Song`) only after you write `equals` (lecture 7).
4. **Never remove from a list inside a for-each loop over that same list** (`ConcurrentModificationException`), and
   don't remove in a loop that goes **forwards** with an index: it skips the next element (lecture 5.2).
5. When a method says "return a NEW list", start with `new ArrayList<>()` and `add` to it; the input list stays as it
   was. When it returns `void`, the caller sees the changes you made to **its** list.
6. Write the loops yourself: no streams, no lambdas (`->`), no `removeIf`, no `sort`. The test
   `solvedWithYourOwnLoops` checks that.

The two loops you will write most often in this topic:

```java
for (String word : words) {              // for-each: when you only need the elements
    // ... do something with word
}

for (int i = 0; i < words.size(); i++) { // index loop: when you need the position, or two lists at once
    String word = words.get(i);
    // ... do something with word and i
}
```

---

## Part 1 · Recap 11: `ListBasics`

You write: `src/main/java/sk/upjs/paz1a/tutoring/recap/exercise11/ListBasics.java`. Tests: `ListBasicsTest`.
The `null` checks are already written for you, so you only write the logic. The parameters have the interface type
`List<...>` (lecture 8.2), so your methods work for an `ArrayList` and a `LinkedList` alike.

### Methods A–D (picture 11e)

![Guide pictures for ListBasics, part 1](11e-guide-list-basics-1.png)

### A · `toList` (\*): from an array to a list

**Goal:** `{3, 1, 2}` → `[3, 1, 2]`, `{}` → `[]`. The caller must be able to `add` to your list afterwards.

1. Create a new, empty `ArrayList` of `Integer`s.
2. Walk the array; `add` every value. Each `int` is boxed into an `Integer` automatically (lecture 4.2).
3. Return the list.

```java
List<Integer> result = new ___<>();
for (int value : ___) {
    result.___(value);
}
return result;
```

**Check:** `toListKeepsTheOrder`, `toListOfOneValue`, `emptyArrayGivesEmptyList`, `toListResultCanGrow`,
`toListRejectsNull`.

**Common mistakes**
- `return List.of(...)` or `Arrays.asList(values)`: `List.of` cannot grow (`toListResultCanGrow` fails), and
  `Arrays.asList` on an `int[]` gives a list with ONE element, the array (lecture 4.6).
- `new ArrayList<>(values.length)` and then `set(i, ...)`: the capacity is not the size, `set` on an empty list
  throws.

### B · `sumIgnoringNulls` (\*): add up the boxes that are not empty

**Goal:** `[1, 2, 3]` → `6`, `[1, null, 2]` → `3`, `[null]` → `0`, `[]` → `0`.

1. A `sum` that starts at `0`.
2. Walk the list with a **`Integer`** variable (not `int`: an `int` variable unboxes every element right away, and
   the `null` crashes there).
3. Only when the element is not `null`, add it to `sum`.

```java
for (Integer number : numbers) {
    if (number ___ null) {
        sum += number;       // unboxing happens here, safely
    }
}
```

**Check:** `sumsAllNumbers`, `sumWithNegativeNumbers`, `sumSkipsNulls`, `sumSkipsNullsAtBothEnds`,
`sumOfOnlyNullsIsZero`, `sumOfEmptyListIsZero`, `sumRejectsNull`.

**Common mistakes**
- `for (int n : numbers)`: the crash happens in the loop header, before your `if` can help (lecture 4.3).
- `if (number != 0)`: compares with zero, not with `null`, and unboxes `null` → `NullPointerException`.

### C · `indexOfMax` (\*): where is the largest?

**Goal:** `[3, 9, 2, 9]` → `1` (the first 9), `[-5, -2, -9]` → `1`, `[4]` → `0`, `[]` → `-1`.

This is pattern 11.3 of the lecture (the best so far), remembering an **index** instead of a value.

1. The empty list has no largest element: return `-1` first.
2. `best = 0`: the first element is the best one seen so far.
3. Walk the other indexes `1 … size() - 1`. When the element at `i` is **greater** than the element at `best`,
   `best = i`.
4. Return `best`.

**Check:** `maxInTheMiddle`, `maxAtTheStartAndAtTheEnd`, `tieGivesTheFirstIndex`, `maxOfNegativeNumbers`,
`maxOfBigNumbers`, `maxOfOneElement`, `maxOfEmptyListIsMinusOne`, `indexOfMaxRejectsNull`.

**Common mistakes**
- `>=` instead of `>`: on a tie the index moves to the LAST maximum.
- Starting with `max = 0`: `[-5, -2, -9]` then has no element "greater than the best", and you return the wrong
  index.
- `get(i) > get(best)` is fine: `>` unboxes both sides. (Only `==` between two boxes is a trap.)

### D · `longerThan` (\*): filter into a new list

**Goal:** `(["a", "tree", "is", "green"], 2)` → `["tree", "green"]`; `(["ab", "abc"], 2)` → `["abc"]`.

Pattern 11.2 (filter).

1. A new, empty result list.
2. Walk the words; every word with **more** than `length` characters goes into the result.
3. Return the result. Never touch the input list.

**Check:** `keepsOnlyLongerWords`, `exactlyThatLongIsNotLonger`, `longerThanLeavesTheOriginalAlone`,
`longerThanAlwaysReturnsANewList`, `noWordIsLongEnough`, `longerThanOfEmptyList`, `longerThanRejectsNull`.

**Common mistakes**
- `>=` instead of `>`: a word of exactly `length` characters is not longer.
- Removing the short words from `words` instead of building a new list: the caller's list changes.
- `return words;` when every word passes: the test wants a NEW list every time.

### Methods E–I (picture 11f)

![Guide pictures for ListBasics, part 2](11f-guide-list-basics-2.png)

### E · `withoutDuplicates` (\*\*): each word once

**Goal:** `["b", "a", "b", "c", "a"]` → `["b", "a", "c"]`; `["a", "A", "a"]` → `["a", "A"]`.

1. A new, empty result list.
2. Walk the words. Ask the **result** list: do you already contain this word? Only if not, add it.
3. Return the result.

```java
if (!result.___(word)) {
    result.add(word);
}
```

The first occurrence is kept automatically, because it is the first to reach the result.

**Check:** `duplicatesDisappear`, `upperAndLowerCaseDiffer`, `duplicatesMadeAtRuntimeAreFoundToo`,
`withoutDuplicatesLeavesTheOriginalAlone`, `listWithoutDuplicatesIsCopied`, `withoutDuplicatesOfEmptyList`,
`withoutDuplicatesRejectsNull`.

**Common mistakes**
- Comparing words with `==` in your own inner loop: `duplicatesMadeAtRuntimeAreFoundToo` builds a word with
  `new String(...)`. `contains` uses `equals`, which is right (lecture 3.3).
- Asking `words.contains(word)` (the INPUT list): it always contains the word, so nothing gets added.

### F · `removeShorterThan` (\*\*): remove from the caller's list

**Goal:** `(["a", "b", "tree", "c", "d"], 2)` → the same list becomes `["tree"]`.

Read lecture 5.2 and 5.3 first: this method is exactly the "removing while walking" problem.

1. Pick one of the two safe ways that change the list in place:
   - an **index loop backwards**, from `size() - 1` down to `0`, calling `remove(i)` for each short word, or
   - an **`Iterator`**: `while (it.hasNext())`, look at `it.next()`, and call `it.remove()` for each short word.
2. A word goes when its length is **less than** `length`.
3. Nothing to return.

```java
for (int i = ___; i >= ___; i--) {
    if (___) {
        words.remove(i);
    }
}
```

Trace `["a", "b", "tree"]` with length 2 on paper, once forwards (to see the bug) and once backwards.

**Check:** `removesNeighbouringShortWords`, `remainingWordsKeepTheirOrder`, `exactlyThatLongStays`,
`everyWordCanBeRemoved`, `nothingToRemove`, `removeShorterThanWorksForALinkedListToo`, `removeShorterThanOnEmptyList`,
`removeShorterThanRejectsNull`.

**Common mistakes**
- A for-each with `words.remove(word)`: `ConcurrentModificationException`.
- `for (int i = 0; i < words.size(); i++)` with `remove(i)`: `"a"` goes, `"b"` slides to index 0, `i` becomes 1
  and `"b"` is never checked. `removesNeighbouringShortWords` catches exactly this.
- `words = new ArrayList<>(...)` inside the method: that only moves your local arrow; the caller's list does not
  change (topic 08).

### G · `removeEvery` (\*\*): remove a value, not an index

**Goal:** `([7, 3, 7, 0, 7, 9, 7, 1], 7)` → the list becomes `[3, 0, 9, 1]`; `([1, 2, 3], 9)` → unchanged.

Read lecture 4.5 first: `numbers.remove(7)` with an `int` removes **index** 7.

Three ways work; pick one:

- the backwards index loop of method F, comparing each element with `value`;
- an `Iterator` with `it.remove()`;
- `remove(Integer.valueOf(value))` (which removes the **first** occurrence and returns `true`) again and again, as
  long as it returns `true`.

```java
while (numbers.remove(___.valueOf(value))) {
    // the work is done in the condition; the loop ends when there is nothing left to remove
}
```

**Check:** `removesEveryOccurrence`, `removesNeighbouringOccurrences`, `missingValueChangesNothing`,
`removesNegativeValues`, `removesBigValues`, `canRemoveEverything`, `removeEveryOnEmptyList`, `removeEveryRejectsNull`.

**Common mistakes**
- `numbers.remove(value)`: with `[1, 2, 3]` and 9 it throws `IndexOutOfBoundsException: Index 9 out of bounds`; with
  -1 it throws as well. `missingValueChangesNothing` and `removesNegativeValues` catch it.
- Comparing two boxes with `==` (for example `Integer target = value;` and then `get(i) == target`): fine for 7,
  wrong for 1000 (`removesBigValues`). `get(i) == value` with an `int value` is fine: one side is a number.

### H · `insertSorted` (\*\*): find the place, insert once

**Goal:** `([1, 4, 9], 5)` → `[1, 4, 5, 9]`; `([2, 3], 1)` → `[1, 2, 3]`; `([2, 3], 7)` → `[2, 3, 7]`; `([], 3)` → `[3]`.

1. Find the index where `value` belongs: start at `0` and move on **as long as** the index is still inside the list
   **and** the element there is smaller than `value`.
2. Insert with `sorted.add(index, value)`. It moves the later elements to the right for you (lecture 3.2).
3. Insert exactly once, then stop.

```java
int index = 0;
while (index < ___ && sorted.get(index) < ___) {
    index++;
}
sorted.add(___, ___);
```

Why must `index < size()` come **first** in the condition? (Think about `([2, 3], 7)`, and about how `&&` stops.)

**Check:** `insertsInTheMiddle`, `insertsAtTheStart`, `insertsAtTheEnd`, `insertsIntoEmptyList`, `insertsADuplicate`,
`insertsANegativeNumber`, `insertsManyNumbersOneByOne`, `insertSortedRejectsNull`.

**Common mistakes**
- `add(value)` then sorting: not allowed here, and slower.
- Calling `add(i, value)` **inside** a for loop over the list: the list grows while you walk it, and you insert again
  and again.
- Forgetting the "after the last element" case: when the loop runs to the end, `index == size()`, and
  `add(size(), value)` is allowed: it adds at the end.

### I · `countMatches` (\*\*): two lists side by side

**Goal:** `([1000, 5, 7], [1000, 6, 7, 8])` → `2`; `([1, 2], [2, 1])` → `0`; `([4], [4, 4, 4])` → `1`.

Pattern 11.4 of the lecture.

1. Only indexes that exist in **both** lists count: the loop goes up to the smaller size (`Math.min`).
2. For each index, compare the two elements with **`equals`**, and count the matches.

**Check:** `countsSamePositions`, `identicalSmallLists`, `identicalBigNumbers`, `sameNumbersAtDifferentPositionsDoNotCount`,
`onlyPositionsInBothListsCount`, `emptyListHasNoMatches`, `countMatchesRejectsNull`.

**Common mistakes**
- `a.get(i) == b.get(i)`: two `Integer` objects. It works for 5 and 7 (cached boxes) and fails for 1000
  (lecture 4.4). `identicalBigNumbers` catches this.
- Looping up to `a.size()` only: when `b` is shorter, `b.get(i)` throws.

---

## Part 2 · Exercise 11: `Playlist` and `Song`

You write: `src/main/java/sk/upjs/paz1a/tutoring/exercise11/Playlist.java` (methods A–F, H, I) and `Song.java`
(method G). Tests: `PlaylistTest`. Go in order: method H needs G.

A `Playlist` **has** a list of songs (a HAS-A relationship, lecture 6.2): the private field
`private final List<Song> songs = new ArrayList<>();`. `add`, `size` and `get` are already written: read them first.
This time **you** write the input checks where the Javadoc says `@throws`. A `Song` never changes after it is
created (it has no setters), like a String.

### Methods A–D (picture 11g)

![Guide pictures for Playlist, part 1](11g-guide-playlist-1.png)

### A · `totalSeconds` (\*): add up the lengths

**Goal:** songs of 200, 150 and 95 seconds → `445`; an empty playlist → `0`.

Pattern 11.1 (accumulate): a for-each over `songs`, adding `song.getSeconds()` to a running total.

**Check:** `totalOfThreeSongs`, `songAddedTwiceCountsTwice`, `emptyPlaylistPlaysZeroSeconds`.

**Common mistakes**
- Walking `songs.size()` times but always reading `songs.get(0)`.
- Using `getSongs()` (method E) here before it works: inside the class, use the field `songs` directly.

### B · `longest` (\*): the best song so far

**Goal:** the song with the most seconds; on a tie the one that comes first; an empty playlist → `null`.

Pattern 11.3: start with `Song best = null` ("nothing seen yet"). For every song: if there is no best yet, **or**
this song is strictly longer than the best, it becomes the best. Return `best` (which is still `null` for an empty
playlist: no special case needed).

```java
if (best == null || song.getSeconds() ___ best.getSeconds()) {
    best = song;
}
```

**Check:** `longestInTheMiddle`, `longestAtTheEnd`, `tieGivesTheFirstSong`, `longestOfOneSong`,
`emptyPlaylistHasNoLongestSong`.

**Common mistakes**
- `best.getSeconds()` while `best` is still `null`: `NullPointerException` in the first round. The `best == null`
  check must come **first** (the `||` then skips the rest).
- `>=`: a tie then replaces the first song with a later one.

### C · `byArtist` (\*): a new list of one artist's songs

**Goal:** for `[Rain (Ana), Sun (Bo), Wind (Ana)]`, `byArtist("Ana")` → `[Rain, Wind]`, `byArtist("Zed")` → `[]`.

1. `null` artist → `IllegalArgumentException` (you write this check).
2. Pattern 11.2 (filter): a new list; add every song whose artist **equals** the given artist.
3. Return the new list. The playlist does not change.

**Check:** `byArtistKeepsPlaylistOrder`, `unknownArtistGivesEmptyList`, `byArtistIsCaseSensitive`,
`byArtistComparesTheCharacters`, `byArtistLeavesThePlaylistAlone`, `byArtistRejectsNull`.

**Common mistakes**
- `song.getArtist() == artist`: compares arrows. `byArtistComparesTheCharacters` passes an artist made with
  `new String(...)`.
- `equalsIgnoreCase`: the Javadoc says artists are compared exactly.

### D · `moveUp` (\*\*): swap with the song above

**Goal:** `[A, B, C]` → `moveUp(2)` → `[A, C, B]`; `moveUp(0)` changes nothing; `moveUp(3)` or `moveUp(-1)` throws
`IndexOutOfBoundsException`.

1. **First** check the index: if it is below `0` or not below `size()`, throw
   `new IndexOutOfBoundsException(...)` with a helpful message.
2. Index `0`: nothing to do, `return`.
3. Otherwise swap the songs at `index - 1` and `index`, like swapping two array cells: remember one of them in a
   variable, then two `set` calls (lecture 11.6).

```java
Song above = songs.get(index - 1);
songs.set(index - 1, ___);
songs.set(index, ___);
```

**Check:** `moveTheLastSongUp`, `moveTheSecondSongUp`, `moveUpTwice`, `firstSongCannotGoHigher`,
`moveUpRejectsMissingIndexes`, `moveUpInAnEmptyPlaylist`.

**Common mistakes**
- Checking `index == 0` before the range check: `moveUp(0)` on an EMPTY playlist must throw, because there is no song
  at index 0 (`moveUpInAnEmptyPlaylist`).
- `remove(index)` + `add(index - 1, song)` also works, but two `set`s are simpler and don't shift anything.
- Two `set`s without the helper variable: the second `set` copies the song you just overwrote.

### Methods E–I (picture 11h)

![Guide pictures for Playlist, part 2](11h-guide-playlist-2.png)

### E · `getSongs` (\*\*): hand out a copy, not your list

**Goal:** the songs in playlist order, as a list the caller may change without changing the playlist.

Read lecture 6.3. `return songs;` would give the caller an arrow to the **private** list: `getSongs().clear()` would
empty the playlist. Return a **new** list with the same songs instead. Lecture 3.4 shows a one-line way to make
such a copy (or write the loop).

The copy may hold the very same `Song` objects (a shallow copy): a `Song` cannot change, so sharing it is safe.

**Check:** `getSongsInPlaylistOrder`, `getSongsReturnsACopy`, `everyCallGivesANewList`, `getSongsOfEmptyPlaylist`.

**Common mistakes**
- `List<Song> copy = songs; return copy;`: that copies the **arrow**, not the list (lecture 6.1).

### F · `removeArtist` (\*\*): remove while walking, and count

**Goal:** `[Rain (Ana), Wind (Ana), Sun (Bo), Fog (Ana), Snow (Cy)]`, `removeArtist("Ana")` → returns `3`, the
playlist becomes `[Sun, Snow]`.

The same problem as `removeShorterThan` (recap method F): use a **backwards** index loop or an **`Iterator`** with
`it.remove()` (lecture 5.3). Count every removal in an `int` and return it at the end. Check `artist` for `null`
first.

**Check:** `removesEverySongOfTheArtist`, `removeUnknownArtist`, `removeTheOnlyArtist`, `removeArtistIsCaseSensitive`,
`removeArtistComparesTheCharacters`, `removeFromEmptyPlaylist`, `removeArtistRejectsNull`.

**Common mistakes**
- for-each + `songs.remove(song)` → `ConcurrentModificationException`.
- A forward index loop: Rain and Wind are neighbours, so Wind is skipped.
- `==` between artist names.

### G · `Song.equals` and `Song.hashCode` (\*\*): when are two songs the same?

**Goal:** `new Song("Rain", "Ana", 200).equals(new Song("Rain", "Ana", 200))` → `true`; a different title, artist or
length → `false`; `equals(null)` and `equals("Rain")` → `false` (no exception). Equal songs have equal hash codes.

Follow the four steps of lecture 7.2 (it writes them for a `Point`; your fields are different):

1. The same object (`this == obj`)? → `true`.
2. `obj` is not a `Song` (this includes `null`)? → `false`. Use `instanceof`.
3. Cast: `Song other = (Song) obj;`.
4. Compare the three fields: the `int` with `==`, the two **Strings with `equals`**.

For `hashCode` (lecture 7.3), build one number from the **same three fields**: for example, start from the title's
`hashCode()`, then repeatedly multiply by 31 and add the next field's hash code (the artist's, then the seconds).
`java.util.Objects.hash(...)` does that for you.

**Check:** `songEqualsItself`, `songsWithTheSameDataAreEqual`, `equalsComparesTheCharactersOfTheTitle`,
`differentTitleArtistOrLengthIsNotEqual`, `equalsIsCaseSensitive`, `songIsNotEqualToNull`,
`songIsNotEqualToAnotherType`, `equalSongsHaveEqualHashCodes`, `differentSongsUsuallyHaveDifferentHashCodes`,
`hashSetFindsAnEqualSong`.

**Common mistakes**
- `public boolean equals(Song other)`: that is a new method, not the one from `Object`. Keep the parameter `Object`
  and the `@Override`.
- `title == other.title`: `equalsComparesTheCharactersOfTheTitle` builds the title with `new String(...)`.
- Casting before checking the type: `equals("Rain")` → `ClassCastException`.
- `return 0;` in `hashCode`: legal, but `differentSongsUsuallyHaveDifferentHashCodes` wants a real fingerprint.

### H · `addUnique` (\*\*): add only if not there yet

**Goal:** returns `true` and adds the song at the end when no **equal** song is in the playlist; otherwise returns
`false` and changes nothing.

1. `null` → `IllegalArgumentException`.
2. Ask the list whether it already `contains` the song. Thanks to method G, `contains` now finds an equal song even
   when it is a different object (lecture 3.3).
3. Add or don't, and return what happened.

**Check:** `addUniqueAddsANewSong`, `addUniqueRefusesAnEqualSong`, `addUniqueRefusesTheSameObject`,
`sameTitleByAnotherArtistIsNew`, `addUniqueToEmptyPlaylist`, `addUniqueRejectsNull`.

**Common mistakes**
- `addUniqueRefusesAnEqualSong` fails although your code looks right: method G (`equals`) is not finished yet.
- Comparing only the titles yourself in a loop: two songs with the same title by different artists are different
  (`sameTitleByAnotherArtistIsNew`). Let `equals` decide.

### I · `songsPerArtist` (\*\*\*): a frequency table in a map

**Goal:** `[Rain (Ana), Sun (Bo), Wind (Ana)]` → `{Ana=2, Bo=1}`; an empty playlist → `{}`.

Pattern 11.7 of the lecture (count with a map), and lecture 9.2 for the `Map` methods.

1. A new `HashMap<String, Integer>`: artist → number of songs so far.
2. For every song: is its artist already a key?
   - no → put the artist with count `1`;
   - yes → put the artist with the old count `+ 1` (`put` replaces the old value).
3. Return the map. It is a new map every time, so the caller may change it freely.

```java
String artist = song.getArtist();
if (counts.___(artist)) {
    counts.put(artist, counts.get(artist) + 1);
} else {
    counts.put(artist, ___);
}
```

(`getOrDefault` turns the `if` into one line, lecture 9.2.)

**Check:** `countsSongsPerArtist`, `countsEveryArtist`, `artistsDifferInCase`, `songAddedTwiceIsCountedTwice`,
`emptyPlaylistGivesEmptyMap`, `countsAThousandSongs`, `changingTheMapDoesNotChangeThePlaylist`.

**Common mistakes**
- `counts.put(artist, counts.get(artist) + 1)` without the check: for a new artist `get` returns `null`, and
  `null + 1` throws `NullPointerException` (lecture 4.3).
- Keeping the map in a field and returning it: a second call would count everything twice.

---

**Still stuck?** Trace the smallest failing test on paper: draw the list as boxes with the indexes under them, then
go through your loop one round at a time, writing down `i`, the list and every variable after each round. When you
remove or insert, redraw the list: the indexes of the later elements change. The moment your drawing differs from
what you expected is where the bug is. To watch it while the program runs, print the list inside the loop
(`System.out.println(i + " " + list)`) and delete the print afterwards.
