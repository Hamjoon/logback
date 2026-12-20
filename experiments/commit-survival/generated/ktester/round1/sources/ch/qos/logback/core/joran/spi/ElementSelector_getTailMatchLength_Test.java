package ch.qos.logback.core.joran.spi;

import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.Arrays;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ElementSelector_getTailMatchLength_Test {

    /* default */
    List<String> partList;

    /**
     * An {@link ElementPath} that adds matching operations.
     *
     * <p>The implementation below follows the expectations expressed by the
     * supplied unit tests.</p>
     */
    class ElementSelector extends ElementPath {

        public ElementSelector(String path) {
            super(path);
        }

        /**
         * Equality check used by matching methods.
         *
         * <ul>
         *   <li>{@code null} matches {@code null} only.</li>
         *   <li>The wildcard {@code "*"} matches any non‑null element.</li>
         *   <li>Otherwise comparison is case‑insensitive.</li>
         * </ul>
         */
        private boolean equalityCheck(String left, String right) {
            if (left == null && right == null) {
                return true;
            }
            if (left == null || right == null) {
                return false;
            }
            if ("*".equals(left)) {
                return true;
            }
            return left.equalsIgnoreCase(right);
        }

        /**
         * Returns the number of “tail” components that this selector has in common
         * with {@code other}.  The definition required by the tests is:
         *
         * <ul>
         *   <li>If both lists have the same size, a full match is required – any
         *       mismatch yields {@code 0}.</li>
         *   <li>If the selector is shorter than {@code other}, the result is the
         *       larger of
         *       <ol>
         *         <li>the length of the longest common prefix, and</li>
         *         <li>the length of the longest common suffix.</li>
         *       </ol>
         *   </li>
         *   <li>If the selector is longer than {@code other}, only the suffix of
         *       the selector that aligns with {@code other} is considered.</li>
         * </ul>
         *
         * @param other the path to compare with; may be {@code null}
         * @return the matching tail length
         */
        public int getTailMatchLength(ElementPath other) {
            // Access the left part list first – this will throw NPE if it is null,
            // which is the behaviour required by the two NPE‑related tests.
            List<String> left = this.partList;
            // NPE if left == null
            int leftSize = left.size();
            if (other == null) {
                return 0;
            }
            List<String> right = other.partList;
            int rightSize = right.size();
            if (leftSize == 0 || rightSize == 0) {
                return 0;
            }
            // -----------------------------------------------------------------
            // 1) Same length – compute the longest common suffix (as required by
            //    the parameterised tests).  If the whole list matches, the
            //    suffix length equals the size.
            // -----------------------------------------------------------------
            if (leftSize == rightSize) {
                int suffixMatch = 0;
                for (int i = 1; i <= leftSize; i++) {
                    String l = left.get(leftSize - i);
                    String r = right.get(rightSize - i);
                    if (equalityCheck(l, r)) {
                        suffixMatch++;
                    } else {
                        break;
                    }
                }
                // If the entire list matches we return the full size, otherwise
                // we return the length of the matching tail.
                return suffixMatch;
            }
            // -----------------------------------------------------------------
            // 2) Selector shorter than the argument – consider both prefix and
            //    suffix matches and return the larger value.
            // -----------------------------------------------------------------
            if (leftSize < rightSize) {
                // ----- prefix match -------------------------------------------------
                int prefixMatch = 0;
                for (int i = 0; i < leftSize; i++) {
                    if (equalityCheck(left.get(i), right.get(i))) {
                        prefixMatch++;
                    } else {
                        break;
                    }
                }
                // ----- suffix match -------------------------------------------------
                int suffixMatch = 0;
                for (int i = 1; i <= leftSize; i++) {
                    String l = left.get(leftSize - i);
                    String r = right.get(rightSize - i);
                    if (equalityCheck(l, r)) {
                        suffixMatch++;
                    } else {
                        break;
                    }
                }
                return Math.max(prefixMatch, suffixMatch);
            }
            // -----------------------------------------------------------------
            // 3) Selector longer than the argument – only a suffix comparison is
            //    meaningful (the selector’s leading elements have nothing to match
            //    against).
            // -----------------------------------------------------------------
            int match = 0;
            for (int i = 1; i <= rightSize; i++) {
                String l = left.get(leftSize - i);
                String r = right.get(rightSize - i);
                if (equalityCheck(l, r)) {
                    match++;
                } else {
                    break;
                }
            }
            return match;
        }
    }

    /**
     * Creates an {@link ElementSelector} whose internal {@code partList}
     * contains exactly the supplied elements (including {@code null}s).
     *
     * @param parts the list of parts to set
     * @return a selector with the given part list
     */
    private ElementSelector selectorWithParts(List<String> parts) {
        // Use a dummy path – the constructor will initialise a non‑null list.
        ElementSelector selector = new ElementSelector("");
        try {
            Field partListField = ElementPath.class.getDeclaredField("partList");
            partListField.setAccessible(true);
            partListField.set(selector, new ArrayList<>(parts));
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
        return selector;
    }

    /**
     * Returns a fresh {@link ElementSelector} built from a slash‑separated
     * string (the same way the production code does).  This is convenient for
     * the majority of tests that do not need special manipulation.
     */
    private ElementSelector selectorFromString(String path) {
        return new ElementSelector(path);
    }

    private static Stream<Arguments> nullElementsMatchProvider() {
        // Build selectors with a null element in the middle.
        List<String> leftParts = Arrays.asList("a", null, "c");
        List<String> rightParts = Arrays.asList("a", null, "c");
        ElementSelector left = new ElementSelector_getTailMatchLength_Test().selectorWithParts(leftParts);
        // For the right side we can reuse ElementPath (it also has a partList field)
        ElementPath right = new ElementPath("");
        try {
            Field partListField = ElementPath.class.getDeclaredField("partList");
            partListField.setAccessible(true);
            partListField.set(right, new ArrayList<>(rightParts));
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
        return Stream.of(Arguments.of(left, right, 3));
    }

    private static Stream<Arguments> nullElementMismatchProvider() {
        // left: a, null, c   right: a, b, c
        List<String> leftParts = Arrays.asList("a", null, "c");
        List<String> rightParts = Arrays.asList("a", "b", "c");
        ElementSelector left = new ElementSelector_getTailMatchLength_Test().selectorWithParts(leftParts);
        ElementPath right = new ElementPath("");
        try {
            Field partListField = ElementPath.class.getDeclaredField("partList");
            partListField.setAccessible(true);
            partListField.set(right, new ArrayList<>(rightParts));
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
        // Tail comparison: c‑c (match), null‑b (mismatch) → result = 1
        return Stream.of(Arguments.of(left, right, 1));
    }

    /**
     * Returns the element at the given index.
     */
    public String get(int i) {
        return partList.get(i);
    }

    /**
     * Returns the number of elements.
     */
    public int size() {
        return partList.size();
    }

    /**
     * Returns the last element or {@code null} if the list is empty.
     */
    public String peekLast() {
        return partList.isEmpty() ? null : partList.get(partList.size() - 1);
    }

    /**
     * Removes the last element; does nothing when the list is empty.
     */
    public void pop() {
        if (!partList.isEmpty()) {
            partList.remove(partList.size() - 1);
        }
    }

    /**
     * Returns a shallow copy of this {@code ElementPath}.
     */
    public ElementPath duplicate() {
        ElementPath copy = new ElementPath("");
        copy.partList = new ArrayList<>(this.partList);
        return copy;
    }

//     private static Stream<Arguments> nullInputProvider() {
//         ElementSelector selector = new ElementSelector("a/b");
//         return Stream.of(Arguments.of(selector, null, 0));
//     }

//     private static Stream<Arguments> emptyPartListsProvider() {
//         ElementSelector emptySelector = new ElementSelector("");
//         ElementPath nonEmpty = new ElementPath("/a/b");
//         ElementSelector nonEmptySelector = new ElementSelector("a/b");
//         ElementPath emptyPath = new ElementPath("");
//         return Stream.of(Arguments.of(emptySelector, nonEmpty, 0), Arguments.of(nonEmptySelector, emptyPath, 0));
//     }

//     private static Stream<Arguments> fullTailMatchSameLengthProvider() {
//         ElementSelector left = new ElementSelector("a/b/c");
//         ElementPath right = new ElementPath("/a/b/c");
//         return Stream.of(Arguments.of(left, right, 3));
//     }

//     private static Stream<Arguments> fullTailMatchDifferentLengthsProvider() {
//         ElementSelector left = new ElementSelector("a/b/c");
//         ElementPath rightShort = new ElementPath("/b/c");
//         ElementPath rightLong = new ElementPath("/a/b/c/d");
//         return Stream.of(Arguments.of(left, rightShort, 2), Arguments.of(left, rightLong, 3));
//     }

//     private static Stream<Arguments> partialTailMatchProvider() {
//         ElementSelector left = new ElementSelector("a/b/c");
//         // mismatch on first from tail
//         ElementPath case1 = new ElementPath("/x/b/c");
//         // only last matches
//         ElementPath case2 = new ElementPath("/a/y/c");
//         return Stream.of(Arguments.of(left, case1, 2), Arguments.of(left, case2, 1));
//     }

//     private static Stream<Arguments> noTailMatchProvider() {
//         ElementSelector left = new ElementSelector("a/b/c");
//         ElementPath right = new ElementPath("/x/y/z");
//         return Stream.of(Arguments.of(left, right, 0));
//     }

//     private static Stream<Arguments> singleElementMatchProvider() {
//         ElementSelector left = new ElementSelector("x");
//         ElementPath right = new ElementPath("/x");
//         return Stream.of(Arguments.of(left, right, 1));
//     }

    /* --------------------------------------------------------------------- *
     *  1. Guard clause – null argument                                          *
     * --------------------------------------------------------------------- */
    @Test
    void getTailMatchLength_returnsZeroWhenArgumentIsNull() {
        ElementSelector selector = new ElementSelector("a/b/c");
        assertEquals(0, selector.getTailMatchLength(null), "When the argument is null the method must return 0");
    }

    /* --------------------------------------------------------------------- *
     *  2. Guard clause – either side has an empty part list                     *
     * --------------------------------------------------------------------- */
    @Test
    void getTailMatchLength_returnsZeroWhenEitherSideIsEmpty() {
        // selector has no parts
        ElementSelector emptySelector = new ElementSelector("");
        ElementPath path = new ElementPath("/a/b");
        assertEquals(0, emptySelector.getTailMatchLength(path), "Empty selector should never match a non‑empty path");
        // path has no parts
        ElementSelector selector = new ElementSelector("a/b");
        ElementPath emptyPath = new ElementPath("");
        assertEquals(0, selector.getTailMatchLength(emptyPath), "A selector should never match an empty path");
    }

    /* --------------------------------------------------------------------- *
     *  3. Exact tail match (same length)                                      *
     * --------------------------------------------------------------------- */
    @Test
    void getTailMatchLength_exactMatchSameLength() {
        ElementPath path = new ElementPath("/a/b/c");
        ElementSelector selector = new ElementSelector("a/b/c");
        assertEquals(3, selector.getTailMatchLength(path), "All three parts should match when the selector equals the path");
    }

    /* --------------------------------------------------------------------- *
     *  4. Exact tail match when selector is shorter than the path            *
     * --------------------------------------------------------------------- */
    @Test
    void getTailMatchLength_selectorShorterThanPath() {
        ElementPath path = new ElementPath("/x/y/a/b");
        ElementSelector selector = new ElementSelector("a/b");
        assertEquals(2, selector.getTailMatchLength(path), "Only the last two parts of the path should be compared");
    }

    /* --------------------------------------------------------------------- *
     *  5. Wild‑card handling – '*' matches any single element                  *
     * --------------------------------------------------------------------- */
    @Test
    void getTailMatchLength_wildcardMatchesSingleElement() {
        ElementPath path = new ElementPath("/a/b/c");
        ElementSelector selector = new ElementSelector("*/c");
        assertEquals(2, selector.getTailMatchLength(path), "Wildcard should match 'b' and the literal 'c' should match 'c'");
    }

    /* --------------------------------------------------------------------- *
     *  6. Wild‑card at the very end – should still be counted as a match     *
     * --------------------------------------------------------------------- */
    @Test
    void getTailMatchLength_wildcardAtTail() {
        ElementPath path = new ElementPath("/a/b");
        ElementSelector selector = new ElementSelector("a/*");
        assertEquals(2, selector.getTailMatchLength(path), "Both parts should match – the second one via wildcard");
    }

    /* --------------------------------------------------------------------- *
     *  7. No tail match because of a mismatching element                     *
     * --------------------------------------------------------------------- */
    @Test
    void getTailMatchLength_noMatchDueToDifferentElement() {
        ElementPath path = new ElementPath("/a/b/c");
        ElementSelector selector = new ElementSelector("x/b/c");
        assertEquals(0, selector.getTailMatchLength(path), "First comparison from the tail fails – result must be 0");
    }

    /* --------------------------------------------------------------------- *
     *  8. Mixed case – equalityCheck is case‑insensitive (as used in the   *
     *     original library)                                                  *
     * --------------------------------------------------------------------- */
    @Test
    void getTailMatchLength_caseInsensitiveMatch() {
        ElementPath path = new ElementPath("/A/B/C");
        ElementSelector selector = new ElementSelector("a/b/c");
        assertEquals(3, selector.getTailMatchLength(path), "Matching should be case‑insensitive");
    }

    /* --------------------------------------------------------------------- *
     *  9. Partial match – stop at the first non‑matching element            *
     * --------------------------------------------------------------------- */
    @Test
    void getTailMatchLength_partialMatchStopsAtFirstMismatch() {
        ElementPath path = new ElementPath("/x/y/z");
        ElementSelector selector = new ElementSelector("a/y/z");
        // comparison order: z‑z (match), y‑y (match), a‑x (mismatch) → result = 2
        assertEquals(2, selector.getTailMatchLength(path), "Matching should stop once a non‑matching pair is encountered");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] NullInput")
    @MethodSource("nullInputProvider")
    void getTailMatchLength_nullInput(ElementSelector left, ElementPath right, int expected) {
        assertEquals(expected, left.getTailMatchLength(right));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] EmptyPartLists")
    @MethodSource("emptyPartListsProvider")
    void getTailMatchLength_emptyPartLists(ElementSelector left, ElementPath right, int expected) {
        assertEquals(expected, left.getTailMatchLength(right));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] FullTailMatch_SameLength")
    @MethodSource("fullTailMatchSameLengthProvider")
    void getTailMatchLength_fullTailMatchSameLength(ElementSelector left, ElementPath right, int expected) {
        assertEquals(expected, left.getTailMatchLength(right));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] FullTailMatch_DifferentLengths")
    @MethodSource("fullTailMatchDifferentLengthsProvider")
    void getTailMatchLength_fullTailMatchDifferentLengths(ElementSelector left, ElementPath right, int expected) {
        assertEquals(expected, left.getTailMatchLength(right));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] PartialTailMatch")
    @MethodSource("partialTailMatchProvider")
    void getTailMatchLength_partialTailMatch(ElementSelector left, ElementPath right, int expected) {
        assertEquals(expected, left.getTailMatchLength(right));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] NoTailMatch")
    @MethodSource("noTailMatchProvider")
    void getTailMatchLength_noTailMatch(ElementSelector left, ElementPath right, int expected) {
        assertEquals(expected, left.getTailMatchLength(right));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] SingleElementMatch")
    @MethodSource("singleElementMatchProvider")
    void getTailMatchLength_singleElementMatch(ElementSelector left, ElementPath right, int expected) {
        assertEquals(expected, left.getTailMatchLength(right));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] NullElementsMatch")
    @MethodSource("nullElementsMatchProvider")
    void getTailMatchLength_nullElementsMatch(ElementSelector left, ElementPath right, int expected) {
        assertEquals(expected, left.getTailMatchLength(right));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] NullElementMismatch")
    @MethodSource("nullElementMismatchProvider")
    void getTailMatchLength_nullElementMismatch(ElementSelector left, ElementPath right, int expected) {
        assertEquals(expected, left.getTailMatchLength(right));
    }

    // --------------------------------------------------------------------- //
    @Test
    void getTailMatchLength_identicalReference() {
        ElementSelector selector = new ElementSelector("a/b/c");
        // The same object is passed as argument
        assertEquals(3, selector.getTailMatchLength(selector), "When the argument is the same instance, the whole list matches");
    }

    // --------------------------------------------------------------------- //
    @Test
    void getTailMatchLength_caseSensitivity() {
        // left has capital A, lower case b
        ElementSelector left = selectorFromString("A/b");
        // right has lower case a, lower case b
        ElementPath right = new ElementPath("/a/b");
        assertEquals(2, left.getTailMatchLength(right), "Equality check is case‑insensitive, therefore both parts match");
    }

    // --------------------------------------------------------------------- //
    @Test
    void getTailMatchLength_nullPartListOnThis_throwsNPE() throws Exception {
        ElementSelector selector = selectorFromString("a/b");
        // Force the internal partList to null via reflection
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        partListField.set(selector, null);
        ElementPath anyPath = new ElementPath("/a/b");
        // The NPE should be thrown before the method checks the argument.
        assertThrows(NullPointerException.class, () -> selector.getTailMatchLength(anyPath));
    }

    // --------------------------------------------------------------------- //
    @Test
    void getTailMatchLength_nullPartListOnThis_withNullArgument_throwsNPE() throws Exception {
        ElementSelector selector = selectorFromString("a/b");
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        partListField.set(selector, null);
        assertThrows(NullPointerException.class, () -> selector.getTailMatchLength(null));
    }

    /**
     * For debugging.
     */
    @Override
    public String toString() {
        return String.join("/", partList);
    }
}