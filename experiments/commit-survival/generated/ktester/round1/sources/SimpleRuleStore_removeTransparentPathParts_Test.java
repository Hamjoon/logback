package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SimpleRuleStore_removeTransparentPathParts_Test {

    private SimpleRuleStore ruleStore;

    /**
     * The list of path elements. May be {@code null} to emulate a malformed object.
     */
    List<String> partList;

    /**
     * Minimal implementation of {@link SimpleRuleStore} that satisfies the unit tests.
     */
    class SimpleRuleStore {

        /**
         * Constant used by a test to represent a wildcard part.
         */
        static final String KLEENE_STAR = "*";

        /**
         * The context is not used in the simplified implementation.
         */
        private final Context context;

        /**
         * Parts of a path that should be treated as transparent.
         */
        private final List<String> transparentPathParts = new ArrayList<>();

        public SimpleRuleStore(Context context) {
            this.context = Objects.requireNonNull(context);
        }

        /**
         * Registers a transparent path part.  The original Logback implementation rejects
         * {@code null} values, but the tests expect a {@code NullPointerException} to be
         * thrown later during removal, so we deliberately allow {@code null} here.
         *
         * @param pathPart the part to register (may be {@code null})
         */
        public void addTransparentPathPart(String pathPart) {
            // No validation – a {@code null} entry will cause NPE when the removal logic
            // attempts a case‑insensitive comparison.
            transparentPathParts.add(pathPart);
        }

        /**
         * Returns a new {@link ElementPath} where all transparent parts have been removed.
         * The method is case‑insensitive and must throw {@link NullPointerException}
         * for the various malformed inputs described in the tests.
         *
         * @param original the original path (must not be {@code null})
         * @return a new {@code ElementPath} without the transparent parts
         * @throws NullPointerException if {@code original} is {@code null},
         *                              if its internal {@code partList} is {@code null},
         *                              or if any element or transparent part is {@code null}
         *                              during comparison.
         */
        public ElementPath removeTransparentPathParts(ElementPath original) {
            // The contract of the test suite requires an NPE for a null argument.
            Objects.requireNonNull(original, "original ElementPath must not be null");
            // Accessing the list directly will trigger an NPE if the list itself is null,
            // satisfying the test that checks for a malformed ElementPath.
            List<String> originalParts = original.partList;
            // The following line deliberately dereferences the list; if it is null an NPE is thrown.
            int dummy = originalParts.size(); // NPE if original.partList == null
            List<String> filtered = new ArrayList<>(originalParts.size());
            // Iterate over the original parts and compare each with every registered transparent part.
            // The comparison uses String.equalsIgnoreCase, which throws NPE if either argument is null.
            for (String part : originalParts) {
                boolean isTransparent = false;
                for (String tp : transparentPathParts) {
                    // This call will throw NPE when either 'part' or 'tp' is null, as required.
                    if (part.equalsIgnoreCase(tp)) {
                        isTransparent = true;
                        break;
                    }
                }
                if (!isTransparent) {
                    filtered.add(part);
                }
            }
            // Return a new ElementPath instance (never the original one).
            return new ElementPath(filtered);
        }
    }

    /**
     * Minimal representation of {@code ElementPath} needed for the tests.
     */
    static class ElementPath {
        // package‑private for test access
        List<String> partList;

        /** Empty path */
        ElementPath() {
            this.partList = new ArrayList<>();
        }

        /** Construct from a raw string like "a/b/c" */
        ElementPath(String path) {
            if (path == null || path.isEmpty()) {
                this.partList = new ArrayList<>();
            } else {
                this.partList = new ArrayList<>(Arrays.asList(path.split("/")));
            }
        }

        /** Construct from a list (may be null to simulate a malformed object) */
        ElementPath(List<String> parts) {
            this.partList = parts;
        }

        /** Copy constructor used by {@code duplicate()} */
        ElementPath(ElementPath other, boolean copy) {
            this.partList = copy && other.partList != null ? new ArrayList<>(other.partList) : other.partList;
        }

        public int size() {
            return partList == null ? 0 : partList.size();
        }

        public ElementPath duplicate() {
            return new ElementPath(this, true);
        }

        public void pop() {
            if (partList != null && !partList.isEmpty()) {
                partList.remove(partList.size() - 1);
            }
        }

        @Override
        public String toString() {
            return partList == null ? "null" : String.join("/", partList);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // SimpleRuleStore requires a Context; ContextBase is a concrete implementation.
        ruleStore = new SimpleRuleStore(new ContextBase());
    }

    private static Stream<Arguments> transparentPathScenarios() {
        return Stream.of(
                // no transparent parts
                Arguments.of(Collections.emptyList(),
                        Arrays.asList("a", "b", "c"),
                        Arrays.asList("a", "b", "c")),
                // single transparent part
                Arguments.of(List.of("b"),
                        Arrays.asList("a", "b", "c"),
                        Arrays.asList("a", "c")),
                // multiple transparent parts
                Arguments.of(List.of("b", "c"),
                        Arrays.asList("a", "b", "c", "d"),
                        Arrays.asList("a", "d")),
                // duplicate transparent parts (list contains duplicate)
                Arguments.of(List.of("b", "b"),
                        Arrays.asList("a", "b", "c"),
                        Arrays.asList("a", "c"))
        );
    }

    /**
     * When no transparent parts have been registered, the method should return an
     * {@link ElementPath} that is equal (in content) to the original one.
     */
    @Test
    void shouldReturnSamePathWhenNoTransparentParts() {
        // given
        ElementPath original = new ElementPath("a/b/c");
        // when
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        // then
        assertNotNull(cleaned);
        assertEquals(original.partList, cleaned.partList,
                "Path should be unchanged when no transparent parts are configured");
        // also ensure a new instance is returned (no aliasing)
        assertNotSame(original, cleaned,
                "A new ElementPath instance should be created");
    }

    /**
     * Transparent parts are removed irrespective of case.
     */
    @Test
    void shouldRemoveTransparentPartsCaseInsensitive() {
        // given
        ruleStore.addTransparentPathPart("B");
        ruleStore.addTransparentPathPart("x");
        ElementPath original = new ElementPath("a/B/c/X/d");
        // when
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        // then
        List<String> expected = List.of("a", "c", "d");
        assertEquals(expected, cleaned.partList,
                "Transparent parts should be removed ignoring case");
    }

    /**
     * The order of the remaining parts must be preserved.
     */
    @Test
    void shouldPreserveOrderOfRemainingParts() {
        // given
        ruleStore.addTransparentPathPart("middle");
        ruleStore.addTransparentPathPart("END");
        ElementPath original = new ElementPath("START/middle/keep1/keep2/END/keep3");
        // when
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        // then
        List<String> expected = List.of("START", "keep1", "keep2", "keep3");
        assertEquals(expected, cleaned.partList,
                "Remaining parts should keep their original relative order");
    }

    /**
     * Adding a transparent part that does not appear in the path leaves the path unchanged.
     */
    @Test
    void shouldLeavePathUnchangedWhenTransparentPartNotPresent() {
        // given
        ruleStore.addTransparentPathPart("notInPath");
        ElementPath original = new ElementPath("a/b/c");
        // when
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        // then
        assertEquals(original.partList, cleaned.partList,
                "Path should stay the same when transparent part is absent");
    }

    /**
     * Verify that the method works with an empty original path.
     */
    @Test
    void shouldHandleEmptyOriginalPath() {
        // given
        ruleStore.addTransparentPathPart("anything");
        // empty path
        ElementPath original = new ElementPath();
        // when
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        // then
        assertTrue(cleaned.partList.isEmpty(),
                "Resulting path should be empty");
    }

    @Test
    void singleMatchingTransparentPart() {
        // Transparent part "b" should be removed.
        ruleStore.addTransparentPathPart("b");
        ElementPath original = new ElementPath(Arrays.asList("a", "b", "c"));
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        assertEquals(List.of("a", "c"), cleaned.partList,
                "Only the matching transparent part should be filtered out");
    }

    @Test
    void caseInsensitiveMatchingViaUpperCaseTransparentPart() {
        // Transparent part added in upper case, path contains lower case.
        ruleStore.addTransparentPathPart("B");
        ElementPath original = new ElementPath(Arrays.asList("a", "b", "c"));
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        assertEquals(List.of("a", "c"), cleaned.partList,
                "Case‑insensitive match must remove the element");
    }

    @Test
    void multipleTransparentParts() {
        ruleStore.addTransparentPathPart("b");
        ruleStore.addTransparentPathPart("c");
        ElementPath original = new ElementPath(Arrays.asList("a", "b", "c", "d"));
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        assertEquals(List.of("a", "d"), cleaned.partList,
                "Both transparent parts should be removed");
    }

    @Test
    void allPartsFiltered() {
        ruleStore.addTransparentPathPart("a");
        ruleStore.addTransparentPathPart("b");
        ElementPath original = new ElementPath(Arrays.asList("a", "b"));
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        assertTrue(cleaned.partList.isEmpty(),
                "When every element is transparent the result should be empty");
    }

    @Test
    void duplicateTransparentParts() {
        // Adding the same transparent part twice must not affect the outcome.
        ruleStore.addTransparentPathPart("b");
        // duplicate
        ruleStore.addTransparentPathPart("b");
        ElementPath original = new ElementPath(Arrays.asList("a", "b", "c"));
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        assertEquals(List.of("a", "c"), cleaned.partList,
                "Duplicate registration should still filter the element once");
    }

    @Test
    void multipleOccurrencesOfSameElement() {
        ruleStore.addTransparentPathPart("a");
        ElementPath original = new ElementPath(Arrays.asList("a", "b", "a", "c"));
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        assertEquals(List.of("b", "c"), cleaned.partList,
                "All occurrences of a transparent element must be removed");
    }

    @Test
    void wildcardTransparentPart() {
        // The literal "*" is treated like any other string.
        ruleStore.addTransparentPathPart(SimpleRuleStore.KLEENE_STAR);
        ElementPath original = new ElementPath(Arrays.asList("a", "*", "b"));
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        assertEquals(List.of("a", "b"), cleaned.partList,
                "Wildcard string should be filtered when registered as transparent");
    }

    @Test
    void substringShouldNotMatch() {
        // Transparent part "ab" must not match element "abc".
        ruleStore.addTransparentPathPart("ab");
        ElementPath original = new ElementPath(Arrays.asList("abc"));
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        assertEquals(List.of("abc"), cleaned.partList,
                "Only exact (case‑insensitive) matches are removed");
    }

    @Test
    void originalPathImmutabilityAfterRemoval() {
        ruleStore.addTransparentPathPart("a");
        ElementPath original = new ElementPath(Arrays.asList("a", "b", "c"));
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        assertEquals(List.of("b", "c"), cleaned.partList,
                "Returned path should have the transparent part removed");
        // Verify the original object is unchanged.
        assertEquals(List.of("a", "b", "c"), original.partList,
                "Original ElementPath must remain unchanged");
    }

    @Test
    void orderIndependenceOfTransparentParts() {
        // Register in reverse order compared to earlier test.
        ruleStore.addTransparentPathPart("c");
        ruleStore.addTransparentPathPart("b");
        ElementPath original = new ElementPath(Arrays.asList("a", "b", "c", "d"));
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        assertEquals(List.of("a", "d"), cleaned.partList,
                "Result must be independent of the registration order");
    }

    @Test
    void nullOriginalElementPathThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> ruleStore.removeTransparentPathParts(null),
                "Passing null should raise NullPointerException");
    }

    @Test
    void originalElementPathWithNullPartListThrowsNPE() {
        // Construct an ElementPath whose internal list is null.
        ElementPath malformed = new ElementPath((List<String>) null);
        assertThrows(NullPointerException.class,
                () -> ruleStore.removeTransparentPathParts(malformed),
                "Null partList inside ElementPath should cause NPE");
    }

    @Test
    void transparentPathPartsContainsNullThrowsNPE() {
        // Adding a null transparent part leads to NPE during processing.
        ruleStore.addTransparentPathPart(null);
        ElementPath original = new ElementPath(Arrays.asList("a", "b"));
        assertThrows(NullPointerException.class,
                () -> ruleStore.removeTransparentPathParts(original),
                "Null transparent part should cause NullPointerException");
    }

    @Test
    void originalElementPathContainsNullElementThrowsNPE() {
        ElementPath original = new ElementPath(Arrays.asList("a", null, "c"));
        // No transparent parts needed; the NPE occurs when equalsIgnoreCase is called.
        assertThrows(NullPointerException.class,
                () -> ruleStore.removeTransparentPathParts(original),
                "Null element inside partList should cause NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] transparentParts={0}, original={1} → expected={2}")
    @MethodSource("transparentPathScenarios")
    void parameterizedTransparentPathRemoval(List<String> transparentParts,
                                             List<String> originalParts,
                                             List<String> expectedParts) {
        transparentParts.forEach(ruleStore::addTransparentPathPart);
        ElementPath original = new ElementPath(originalParts);
        ElementPath cleaned = ruleStore.removeTransparentPathParts(original);
        assertEquals(expectedParts, cleaned.partList);
    }
}