package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.List;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ElementPath_push_Test {

    private ElementPath elementPath;

    /**
     * Group: push method - special characters and Unicode
     *
     * Two separate cases: whitespace/escape characters and non‑ASCII characters.
     */
    @Nested
    class SpecialCharactersTests {

        @Test
        void pushStringWithWhitespaceAndEscapes() {
            String special = "sp ace\t\n\r";
            elementPath.push(special);
            assertEquals(1, elementPath.size());
            assertEquals(special, elementPath.get(0));
            assertEquals(special, elementPath.peekLast());
        }

        @Test
        void pushUnicodeString() {
            String unicode = "ユニコード";
            elementPath.push(unicode);
            assertEquals(1, elementPath.size());
            assertEquals(unicode, elementPath.get(0));
            assertEquals(unicode, elementPath.peekLast());
        }
    }

    /**
     * Create a fresh {@link ElementPath} instance before each test so that
     * tests are completely isolated.
     */
    @BeforeEach
    void setupBeforeEach() {
        // uses the no‑arg constructor
        elementPath = new ElementPath();
    }

    /**
     * Verify that a single call to {@code push(String)} stores the supplied
     * element at the end of the internal list.
     */
    @Test
    void pushAddsElementToPath() {
        // given
        String tag = "configuration";
        // when
        elementPath.push(tag);
        // then
        assertEquals(1, elementPath.size(), "size should be 1 after one push");
        assertEquals(tag, elementPath.peekLast(), "peekLast should return the pushed element");
        assertEquals(tag, elementPath.get(0), "element at index 0 should be the pushed value");
    }

    /**
     * Verify that multiple pushes preserve order and increase the size
     * accordingly.
     */
    @Test
    void pushMultipleElementsPreservesOrder() {
        // given
        String[] tags = { "configuration", "appender", "encoder" };
        // when
        for (String t : tags) {
            elementPath.push(t);
        }
        // then
        assertEquals(tags.length, elementPath.size(), "size should match number of pushes");
        for (int i = 0; i < tags.length; i++) {
            assertEquals(tags[i], elementPath.get(i), "element at index " + i + " should match");
        }
        assertEquals(tags[tags.length - 1], elementPath.peekLast(), "peekLast should return the last pushed element");
    }

    /**
     * Verify the behaviour when {@code null} is pushed. The current
     * implementation adds the value to the list, so the list should contain
     * a {@code null} entry and the size should increase.
     */
    @Test
    void pushNullIsAccepted() {
        // given
        String nullTag = null;
        // when
        elementPath.push(nullTag);
        // then
        assertEquals(1, elementPath.size(), "size should be 1 after pushing null");
        assertNull(elementPath.get(0), "the stored element should be null");
        assertNull(elementPath.peekLast(), "peekLast should also return null");
    }

    /**
     * Verify that pushing an empty string does not cause any unexpected
     * behaviour (it is stored as a regular element).
     */
    @Test
    void pushEmptyStringIsStored() {
        // given
        String empty = "";
        // when
        elementPath.push(empty);
        // then
        assertEquals(1, elementPath.size(), "size should be 1 after pushing empty string");
        assertEquals(empty, elementPath.peekLast(), "peekLast should return the empty string");
        assertEquals(empty, elementPath.get(0), "the stored element should be the empty string");
    }

    /**
     * Group: push method - basic functionality
     *
     * Two sequential pushes and verification of order & size.
     */
    @Test
    void pushBasicFunctionalityTwoElements() {
        // first push
        elementPath.push("firstElement");
        assertEquals(1, elementPath.size());
        assertEquals("firstElement", elementPath.get(0));
        assertEquals("firstElement", elementPath.peekLast());
        // second push
        elementPath.push("secondElement");
        assertEquals(2, elementPath.size());
        assertEquals("secondElement", elementPath.get(1));
        assertEquals("secondElement", elementPath.peekLast());
    }

    /**
     * Group: push method - handling null values
     *
     * Already covered by {@link #pushNullIsAccepted()}, but we add an
     * explicit test that pushes null after a non‑null element to ensure the
     * list can hold mixed values.
     */
    @Test
    void pushNullAfterNonNull() {
        elementPath.push("nonNull");
        elementPath.push(null);
        assertEquals(2, elementPath.size());
        assertEquals("nonNull", elementPath.get(0));
        assertNull(elementPath.get(1));
        assertNull(elementPath.peekLast());
    }

    /**
     * Group: push method - multiple sequential pushes
     *
     * Demonstrates a step‑by‑step buildup of the path.
     */
    @Test
    void pushSequentialBuildsPath() {
        elementPath.push("alpha");
        assertEquals(1, elementPath.size());
        assertEquals("alpha", elementPath.peekLast());
        elementPath.push("beta");
        assertEquals(2, elementPath.size());
        assertEquals("beta", elementPath.peekLast());
        elementPath.push("gamma");
        assertEquals(3, elementPath.size());
        assertEquals("gamma", elementPath.peekLast());
        elementPath.push("delta");
        assertEquals(4, elementPath.size());
        assertEquals("delta", elementPath.peekLast());
        List<String> copy = elementPath.getCopyOfPartList();
        assertEquals(List.of("alpha", "beta", "gamma", "delta"), copy, "getCopyOfPartList should reflect the full ordered list");
    }

    /**
     * Group: push method - after pop operation
     *
     * Push two elements, pop once, then push a new element and verify the final
     * state.
     */
    @Test
    void pushAfterPop() {
        // initial pushes
        elementPath.push("first");
        elementPath.push("second");
        assertEquals(2, elementPath.size());
        assertEquals("second", elementPath.peekLast());
        // pop the last element ("second")
        elementPath.pop();
        assertEquals(1, elementPath.size());
        assertEquals("first", elementPath.peekLast());
        // push a new element after pop
        elementPath.push("third");
        assertEquals(2, elementPath.size());
        assertEquals("third", elementPath.peekLast());
        assertEquals("first", elementPath.get(0));
        assertEquals("third", elementPath.get(1));
    }

    /**
     * Group: push method - after duplicate operation
     *
     * Verify that the duplicate is independent from the original after further
     * pushes on each instance.
     */
    @Test
    void pushAfterDuplicateIndependence() {
        // set up original
        elementPath.push("alpha");
        elementPath.push("beta");
        // duplicate
        ElementPath duplicate = elementPath.duplicate();
        // push different elements on each instance
        // original now: alpha, beta, gamma
        elementPath.push("gamma");
        // duplicate now: alpha, beta, delta
        duplicate.push("delta");
        // original assertions
        assertEquals(3, elementPath.size());
        assertEquals("gamma", elementPath.peekLast());
        assertEquals(List.of("alpha", "beta", "gamma"), elementPath.getCopyOfPartList());
        // duplicate assertions
        assertEquals(3, duplicate.size());
        assertEquals("delta", duplicate.peekLast());
        assertEquals(List.of("alpha", "beta", "delta"), duplicate.getCopyOfPartList());
    }

    /**
     * Group: push method - duplicate values
     *
     * Push the same string multiple times and ensure each occurrence is stored.
     */
    @ParameterizedTest(name = "push \"repeat\" {0} times")
    @CsvSource({ "1", "2", "3" })
    void pushDuplicateValues(int repeatCount) {
        String value = "repeat";
        for (int i = 0; i < repeatCount; i++) {
            elementPath.push(value);
        }
        assertEquals(repeatCount, elementPath.size(), "size should match the number of repetitions");
        assertEquals(value, elementPath.peekLast(), "peekLast should be the repeated value");
        assertEquals(List.of(value, value, value).subList(0, repeatCount), elementPath.getCopyOfPartList(), "All entries should be the repeated value");
    }

    /**
     * Group: push method - empty string handling
     *
     * Already covered by {@link #pushEmptyStringIsStored()}, but we also verify
     * that multiple empty strings are stored correctly.
     */
    @Test
    void pushMultipleEmptyStrings() {
        elementPath.push("");
        elementPath.push("");
        assertEquals(2, elementPath.size());
        assertEquals("", elementPath.get(0));
        assertEquals("", elementPath.get(1));
        assertEquals("", elementPath.peekLast());
    }

    /**
     * Group: push method - large number of sequential pushes
     *
     * Push 1,000 uniquely named elements and verify boundaries.
     */
    @Test
    void pushLargeNumberOfElements() {
        final int pushCount = 1000;
        final String prefix = "elem";
        for (int i = 0; i < pushCount; i++) {
            elementPath.push(prefix + i);
        }
        assertEquals(pushCount, elementPath.size(), "size should be equal to the number of pushes");
        assertEquals(prefix + (pushCount - 1), elementPath.peekLast(), "peekLast should be the last generated element");
        assertEquals(prefix + "0", elementPath.get(0), "first element should be correctly stored");
        assertEquals(prefix + (pushCount - 1), elementPath.get(pushCount - 1), "last element should be correctly stored");
    }
}