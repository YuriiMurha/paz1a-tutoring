package sk.upjs.paz1a.tutoring.recap.exercise11;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class ListBasicsTest {

    /** A list that may be changed (List.of alone would be read-only). */
    @SafeVarargs
    private static <T> List<T> listOf(T... values) {
        return new ArrayList<>(Arrays.asList(values));
    }

    // ---------- (*) toList ----------

    @Test
    void toListKeepsTheOrder() {
        assertEquals(List.of(3, 1, 2), ListBasics.toList(new int[]{3, 1, 2}));
    }

    @Test
    void toListOfOneValue() {
        assertEquals(List.of(-7), ListBasics.toList(new int[]{-7}));
    }

    @Test
    void emptyArrayGivesEmptyList() {
        List<Integer> list = ListBasics.toList(new int[0]);
        assertNotNull(list, "Return an empty list, not null");
        assertTrue(list.isEmpty());
    }

    @Test
    void toListResultCanGrow() {
        List<Integer> list = ListBasics.toList(new int[]{1, 2});
        assertNotNull(list);
        assertDoesNotThrow(() -> list.add(3), "Return a normal ArrayList, one the caller can add to");
        assertEquals(List.of(1, 2, 3), list);
    }

    @Test
    void toListRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> ListBasics.toList(null));
    }

    // ---------- (*) sumIgnoringNulls ----------

    @Test
    void sumsAllNumbers() {
        assertEquals(6, ListBasics.sumIgnoringNulls(listOf(1, 2, 3)));
    }

    @Test
    void sumWithNegativeNumbers() {
        assertEquals(6, ListBasics.sumIgnoringNulls(listOf(-4, 10)));
    }

    @Test
    void sumSkipsNulls() {
        assertEquals(3, ListBasics.sumIgnoringNulls(listOf(1, null, 2)),
                "Skip null BEFORE you add: unboxing null throws a NullPointerException");
    }

    @Test
    void sumSkipsNullsAtBothEnds() {
        assertEquals(5, ListBasics.sumIgnoringNulls(listOf(null, 5, null)));
    }

    @Test
    void sumOfOnlyNullsIsZero() {
        assertEquals(0, ListBasics.sumIgnoringNulls(listOf((Integer) null)));
    }

    @Test
    void sumOfEmptyListIsZero() {
        assertEquals(0, ListBasics.sumIgnoringNulls(new ArrayList<>()));
    }

    @Test
    void sumRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> ListBasics.sumIgnoringNulls(null));
    }

    // ---------- (*) indexOfMax ----------

    @Test
    void maxInTheMiddle() {
        assertEquals(1, ListBasics.indexOfMax(listOf(3, 9, 2)));
    }

    @Test
    void maxAtTheStartAndAtTheEnd() {
        assertEquals(0, ListBasics.indexOfMax(listOf(9, 1, 5)));
        assertEquals(2, ListBasics.indexOfMax(listOf(1, 5, 9)), "Does your loop reach the last element?");
    }

    @Test
    void tieGivesTheFirstIndex() {
        assertEquals(1, ListBasics.indexOfMax(listOf(3, 9, 2, 9)), "On a tie, return the FIRST index");
    }

    @Test
    void maxOfNegativeNumbers() {
        assertEquals(1, ListBasics.indexOfMax(listOf(-5, -2, -9)),
                "Start from the first element, not from 0: all numbers may be negative");
    }

    @Test
    void maxOfBigNumbers() {
        assertEquals(1, ListBasics.indexOfMax(listOf(1000, 2000, 2000, 1500)));
    }

    @Test
    void maxOfOneElement() {
        assertEquals(0, ListBasics.indexOfMax(listOf(4)));
    }

    @Test
    void maxOfEmptyListIsMinusOne() {
        assertEquals(-1, ListBasics.indexOfMax(new ArrayList<>()));
    }

    @Test
    void indexOfMaxRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> ListBasics.indexOfMax(null));
    }

    // ---------- (*) longerThan ----------

    @Test
    void keepsOnlyLongerWords() {
        assertEquals(List.of("tree", "green"), ListBasics.longerThan(listOf("a", "tree", "is", "green"), 2));
    }

    @Test
    void exactlyThatLongIsNotLonger() {
        assertEquals(List.of("abc"), ListBasics.longerThan(listOf("ab", "abc"), 2), "MORE than length characters");
    }

    @Test
    void longerThanLeavesTheOriginalAlone() {
        List<String> words = listOf("a", "tree", "is");
        ListBasics.longerThan(words, 2);
        assertEquals(List.of("a", "tree", "is"), words, "Build a NEW list, don't remove from the original");
    }

    @Test
    void longerThanAlwaysReturnsANewList() {
        List<String> words = listOf("long", "words");
        List<String> result = ListBasics.longerThan(words, 1);
        assertEquals(List.of("long", "words"), result);
        assertNotSame(words, result, "Even when every word stays, return a NEW list");
    }

    @Test
    void noWordIsLongEnough() {
        List<String> result = ListBasics.longerThan(listOf("a", "bb"), 5);
        assertNotNull(result, "Return an empty list, not null");
        assertTrue(result.isEmpty());
    }

    @Test
    void longerThanOfEmptyList() {
        assertEquals(List.of(), ListBasics.longerThan(new ArrayList<>(), 0));
    }

    @Test
    void longerThanRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> ListBasics.longerThan(null, 1));
    }

    // ---------- (**) withoutDuplicates ----------

    @Test
    void duplicatesDisappear() {
        assertEquals(List.of("b", "a", "c"), ListBasics.withoutDuplicates(listOf("b", "a", "b", "c", "a")));
    }

    @Test
    void upperAndLowerCaseDiffer() {
        assertEquals(List.of("a", "A"), ListBasics.withoutDuplicates(listOf("a", "A", "a")));
    }

    @Test
    void duplicatesMadeAtRuntimeAreFoundToo() {
        String typed = new String("cat");
        assertEquals(List.of("cat", "dog"), ListBasics.withoutDuplicates(listOf("cat", "dog", typed)),
                "Two different String objects with the same characters are duplicates: compare with equals");
    }

    @Test
    void withoutDuplicatesLeavesTheOriginalAlone() {
        List<String> words = listOf("x", "y", "x");
        ListBasics.withoutDuplicates(words);
        assertEquals(List.of("x", "y", "x"), words, "Build a NEW list");
    }

    @Test
    void listWithoutDuplicatesIsCopied() {
        List<String> words = listOf("one", "two");
        List<String> result = ListBasics.withoutDuplicates(words);
        assertEquals(List.of("one", "two"), result);
        assertNotSame(words, result, "Return a NEW list");
    }

    @Test
    void withoutDuplicatesOfEmptyList() {
        assertEquals(List.of(), ListBasics.withoutDuplicates(new ArrayList<>()));
    }

    @Test
    void withoutDuplicatesRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> ListBasics.withoutDuplicates(null));
    }

    // ---------- (**) removeShorterThan ----------

    @Test
    void removesNeighbouringShortWords() {
        List<String> words = listOf("a", "b", "tree", "c", "d");
        assertDoesNotThrow(() -> ListBasics.removeShorterThan(words, 2),
                "Removing inside a for-each loop throws ConcurrentModificationException (lecture, section 5)");
        assertEquals(List.of("tree"), words,
                "A loop from the front skips the element right after each one it removes");
    }

    @Test
    void remainingWordsKeepTheirOrder() {
        List<String> words = listOf("sun", "a", "moon", "be", "star");
        ListBasics.removeShorterThan(words, 3);
        assertEquals(List.of("sun", "moon", "star"), words);
    }

    @Test
    void exactlyThatLongStays() {
        List<String> words = listOf("ab", "a");
        ListBasics.removeShorterThan(words, 2);
        assertEquals(List.of("ab"), words, "Only words with FEWER than length characters go");
    }

    @Test
    void everyWordCanBeRemoved() {
        List<String> words = listOf("a", "b", "c");
        ListBasics.removeShorterThan(words, 5);
        assertTrue(words.isEmpty());
    }

    @Test
    void nothingToRemove() {
        List<String> words = listOf("long", "words");
        ListBasics.removeShorterThan(words, 2);
        assertEquals(List.of("long", "words"), words);
    }

    @Test
    void removeShorterThanWorksForALinkedListToo() {
        List<String> words = new LinkedList<>(List.of("x", "keep", "y", "z", "this"));
        assertDoesNotThrow(() -> ListBasics.removeShorterThan(words, 2));
        assertEquals(List.of("keep", "this"), words);
    }

    @Test
    void removeShorterThanOnEmptyList() {
        List<String> words = new ArrayList<>();
        ListBasics.removeShorterThan(words, 3);
        assertTrue(words.isEmpty());
    }

    @Test
    void removeShorterThanRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> ListBasics.removeShorterThan(null, 1));
    }

    // ---------- (**) removeEvery ----------

    @Test
    void removesEveryOccurrence() {
        List<Integer> numbers = listOf(7, 3, 7, 0, 7, 9, 7, 1);
        assertDoesNotThrow(() -> ListBasics.removeEvery(numbers, 7),
                "remove(int) removes the element AT THAT INDEX; to remove a value, pass an Integer (lecture, section 4)");
        assertEquals(List.of(3, 0, 9, 1), numbers);
    }

    @Test
    void removesNeighbouringOccurrences() {
        List<Integer> numbers = listOf(5, 5, 5, 1);
        ListBasics.removeEvery(numbers, 5);
        assertEquals(List.of(1), numbers);
    }

    @Test
    void missingValueChangesNothing() {
        List<Integer> numbers = listOf(1, 2, 3);
        assertDoesNotThrow(() -> ListBasics.removeEvery(numbers, 9),
                "remove(9) with an int asks for INDEX 9: pass an Integer to remove a value");
        assertEquals(List.of(1, 2, 3), numbers);
    }

    @Test
    void removesNegativeValues() {
        List<Integer> numbers = listOf(-1, 0, -1);
        assertDoesNotThrow(() -> ListBasics.removeEvery(numbers, -1));
        assertEquals(List.of(0), numbers);
    }

    @Test
    void removesBigValues() {
        List<Integer> numbers = listOf(1000, 2, 1000);
        ListBasics.removeEvery(numbers, 1000);
        assertEquals(List.of(2), numbers, "Integer objects above 127 are different objects: == fails, equals works");
    }

    @Test
    void canRemoveEverything() {
        List<Integer> numbers = listOf(4, 4);
        ListBasics.removeEvery(numbers, 4);
        assertTrue(numbers.isEmpty());
    }

    @Test
    void removeEveryOnEmptyList() {
        List<Integer> numbers = new ArrayList<>();
        ListBasics.removeEvery(numbers, 1);
        assertTrue(numbers.isEmpty());
    }

    @Test
    void removeEveryRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> ListBasics.removeEvery(null, 1));
    }

    // ---------- (**) insertSorted ----------

    @Test
    void insertsInTheMiddle() {
        List<Integer> sorted = listOf(1, 4, 9);
        ListBasics.insertSorted(sorted, 5);
        assertEquals(List.of(1, 4, 5, 9), sorted);
    }

    @Test
    void insertsAtTheStart() {
        List<Integer> sorted = listOf(2, 3);
        ListBasics.insertSorted(sorted, 1);
        assertEquals(List.of(1, 2, 3), sorted);
    }

    @Test
    void insertsAtTheEnd() {
        List<Integer> sorted = listOf(2, 3);
        assertDoesNotThrow(() -> ListBasics.insertSorted(sorted, 7), "Does your search stop at the end of the list?");
        assertEquals(List.of(2, 3, 7), sorted);
    }

    @Test
    void insertsIntoEmptyList() {
        List<Integer> sorted = new ArrayList<>();
        ListBasics.insertSorted(sorted, 3);
        assertEquals(List.of(3), sorted);
    }

    @Test
    void insertsADuplicate() {
        List<Integer> sorted = listOf(1, 4, 9);
        ListBasics.insertSorted(sorted, 4);
        assertEquals(List.of(1, 4, 4, 9), sorted);
    }

    @Test
    void insertsANegativeNumber() {
        List<Integer> sorted = listOf(-5, 0, 5);
        ListBasics.insertSorted(sorted, -1);
        assertEquals(List.of(-5, -1, 0, 5), sorted);
    }

    @Test
    void insertsManyNumbersOneByOne() {
        List<Integer> sorted = new ArrayList<>();
        for (int value : new int[]{50, 10, 40, 20, 30, 10, 60, 0}) {
            ListBasics.insertSorted(sorted, value);
        }
        assertEquals(List.of(0, 10, 10, 20, 30, 40, 50, 60), sorted);
    }

    @Test
    void insertSortedRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> ListBasics.insertSorted(null, 1));
    }

    // ---------- (**) countMatches ----------

    @Test
    void countsSamePositions() {
        assertEquals(2, ListBasics.countMatches(listOf(1000, 5, 7), listOf(1000, 6, 7, 8)),
                "a.get(i) and b.get(i) are Integer objects: compare them with equals, not ==");
    }

    @Test
    void identicalSmallLists() {
        assertEquals(3, ListBasics.countMatches(listOf(1, 2, 3), listOf(1, 2, 3)));
    }

    @Test
    void identicalBigNumbers() {
        List<Integer> a = listOf(1000, 2000, 3000);
        List<Integer> b = listOf(1000, 2000, 3000);
        assertEquals(3, ListBasics.countMatches(a, b),
                "Integer objects above 127 are different objects: == fails, equals works (lecture, section 4)");
    }

    @Test
    void sameNumbersAtDifferentPositionsDoNotCount() {
        assertEquals(0, ListBasics.countMatches(listOf(1, 2), listOf(2, 1)));
    }

    @Test
    void onlyPositionsInBothListsCount() {
        assertEquals(1, ListBasics.countMatches(listOf(4), listOf(4, 4, 4)));
        assertEquals(1, ListBasics.countMatches(listOf(4, 4, 4), listOf(4)));
    }

    @Test
    void emptyListHasNoMatches() {
        assertEquals(0, ListBasics.countMatches(new ArrayList<>(), listOf(4)));
    }

    @Test
    void countMatchesRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> ListBasics.countMatches(null, listOf(1)));
        assertThrows(IllegalArgumentException.class, () -> ListBasics.countMatches(listOf(1), null));
    }

    // ---------- your own loops ----------

    @Test
    void solvedWithYourOwnLoops() throws IOException {
        Path source = Path.of("src/main/java/sk/upjs/paz1a/tutoring/recap/exercise11/ListBasics.java");
        assertTrue(Files.exists(source),
                "Cannot find " + source.toAbsolutePath() + " - run the tests from the project folder");

        String code = Files.readString(source)
                .replaceAll("(?s)/\\*.*?\\*/", "")             // block and Javadoc comments
                .replaceAll("//[^\\n]*", "")                   // line comments
                .replaceAll("\"(\\\\.|[^\"\\\\])*\"", "\"\""); // string literals

        Matcher forbidden = Pattern.compile("->|::|\\bstream\\(|removeIf|\\.sort\\(|\\bsort\\(|forEach\\(")
                .matcher(code);
        if (forbidden.find()) {
            fail("Write the loops yourself: no streams, lambdas, removeIf or sort - found '"
                    + forbidden.group() + "' in the code");
        }
    }
}
