package sk.upjs.paz1a.tutoring.recap.exercise11;

import java.util.ArrayList;
import java.util.List;

/**
 * Recap 11 (part 2) - ArrayList, ordered from easier (*) to harder (**).
 * <p>
 * Every method practises a few methods of a list: {@code add}, {@code get}, {@code set}, {@code size},
 * {@code remove}, {@code contains}, ... The parameters have the type {@code List<...>} (the interface), so the
 * methods work for every kind of list. When a method returns a NEW list, create it with
 * {@code new ArrayList<>()}. A {@code null} list is rejected (already written for you), but an empty list is a
 * valid input with a natural answer.
 * <p>
 * Write the loops yourself: no streams, no lambdas ({@code ->}), no {@code removeIf} and no {@code sort}.
 * A test checks for that. The lecture is in {@code lectures/topic-11-arraylist.md}.
 */
public class ListBasics {

    private ListBasics() {
        // only static methods here, so nobody needs to create a ListBasics object
    }

    /**
     * (*) Returns a NEW list with the values of the array, in the same order:
     * {3, 1, 2} -> [3, 1, 2], {} -> [].
     * The list must be a normal list that can grow: the caller may {@code add} to it afterwards.
     * <p>
     * Hint: {@code add} turns every int into an Integer object for you (autoboxing).
     *
     * @throws IllegalArgumentException if values is null
     */
    public static List<Integer> toList(int[] values) {
        requireNonNull(values);
        // TODO: Implement this
        return null;
    }

    /**
     * (*) Returns the sum of all numbers in the list. A list of Integer can hold {@code null}: skip those:
     * [1, null, 2] -> 3, [null] -> 0, [] -> 0.
     * <p>
     * Careful: turning {@code null} into an int crashes with a NullPointerException, so check BEFORE you add.
     *
     * @throws IllegalArgumentException if numbers is null
     */
    public static int sumIgnoringNulls(List<Integer> numbers) {
        requireNonNull(numbers);
        // TODO: Implement this
        return 0;
    }

    /**
     * (*) Returns the index of the largest number; if it occurs several times, the FIRST such index.
     * [3, 9, 2, 9] -> 1, [-5, -2, -9] -> 1, [4] -> 0, [] -> -1 (there is no largest number).
     * The list contains no {@code null}.
     *
     * @throws IllegalArgumentException if numbers is null
     */
    public static int indexOfMax(List<Integer> numbers) {
        requireNonNull(numbers);
        // TODO: Implement this
        return 0;
    }

    /**
     * (*) Returns a NEW list with the words that have MORE than {@code length} characters, in their original
     * order: (["a", "tree", "is", "green"], 2) -> ["tree", "green"]. The original list does not change.
     * The list contains no {@code null}.
     *
     * @throws IllegalArgumentException if words is null
     */
    public static List<String> longerThan(List<String> words, int length) {
        requireNonNull(words);
        // TODO: Implement this
        return null;
    }

    /**
     * (**) Returns a NEW list with every word only once, in the order of its FIRST occurrence:
     * ["b", "a", "b", "c", "a"] -> ["b", "a", "c"]. Upper and lower case differ: ["a", "A"] stays ["a", "A"].
     * The original list does not change. The list contains no {@code null}.
     * <p>
     * Hint: {@code contains} asks every element {@code equals}, so it compares the characters, not the arrows.
     *
     * @throws IllegalArgumentException if words is null
     */
    public static List<String> withoutDuplicates(List<String> words) {
        requireNonNull(words);
        // TODO: Implement this
        return null;
    }

    /**
     * (**) Removes from THIS list every word with FEWER than {@code length} characters; the other words keep
     * their order: (["a", "b", "tree", "c", "d"], 2) -> the list becomes ["tree"]. Nothing is returned:
     * the caller sees the change in its own list. The list contains no {@code null}.
     * <p>
     * Careful: removing from a list while a for-each loop walks over it throws a
     * ConcurrentModificationException, and a normal loop from the front skips the element right after each
     * one it removes. The lecture (section 5) shows three ways that work.
     *
     * @throws IllegalArgumentException if words is null
     */
    public static void removeShorterThan(List<String> words, int length) {
        requireNonNull(words);
        // TODO: Implement this
    }

    /**
     * (**) Removes every occurrence of {@code value} from THIS list; the other numbers keep their order:
     * ([7, 3, 7, 0, 7, 9, 7, 1], 7) -> the list becomes [3, 0, 9, 1]. If value is not there, nothing changes.
     * The list contains no {@code null}.
     * <p>
     * Careful: {@code numbers.remove(x)} with an int x removes the element AT INDEX x. To remove the VALUE x,
     * the argument must be an Integer object (lecture, section 4).
     *
     * @throws IllegalArgumentException if numbers is null
     */
    public static void removeEvery(List<Integer> numbers, int value) {
        requireNonNull(numbers);
        // TODO: Implement this
    }

    /**
     * (**) The list is sorted from the smallest number to the largest. Inserts value at the right place, so
     * that the list stays sorted: ([1, 4, 9], 5) -> [1, 4, 5, 9], ([2, 3], 1) -> [1, 2, 3],
     * ([2, 3], 7) -> [2, 3, 7], ([], 3) -> [3]. The list contains no {@code null}.
     * <p>
     * Do not sort the whole list: find the right index and use {@code add(index, value)}, which moves the
     * later elements one place to the right for you.
     *
     * @throws IllegalArgumentException if sorted is null
     */
    public static void insertSorted(List<Integer> sorted, int value) {
        requireNonNull(sorted);
        // TODO: Implement this
    }

    /**
     * (**) Counts the positions i (present in BOTH lists) where the two lists hold the same number:
     * ([1000, 5, 7], [1000, 6, 7, 8]) -> 2 (positions 0 and 2), ([1, 2], [2, 1]) -> 0, ([], [4]) -> 0.
     * The lists contain no {@code null}.
     * <p>
     * Careful: {@code a.get(i)} is an Integer OBJECT. {@code ==} on two objects compares arrows, not numbers.
     * It seems to work for small numbers and fails for 1000 (lecture, section 4).
     *
     * @throws IllegalArgumentException if a or b is null
     */
    public static int countMatches(List<Integer> a, List<Integer> b) {
        requireNonNull(a);
        requireNonNull(b);
        // TODO: Implement this
        return 0;
    }

    private static void requireNonNull(Object argument) {
        if (argument == null) {
            throw new IllegalArgumentException("The argument must not be null");
        }
    }
}
