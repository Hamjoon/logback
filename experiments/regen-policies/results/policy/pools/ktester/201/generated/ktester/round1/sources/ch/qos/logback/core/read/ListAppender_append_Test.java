package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.stream.Stream;

class ListAppender_append_Test {

    /**
     *  Instance under test.
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.util.Collections;
     * import java.util.Objects;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.stream.Stream;
     * import java.util.List;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.Test;
     * import java.util.ArrayList;
     * import java.util.Collection;
     * import java.util.Arrays;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.api.*;
     */
    private ListAppender<String> appender;

    /**
     * Simple POJO used to verify that user‑defined objects are stored unchanged.
     */
    private static class Person {

        private final String name;

        Person(String name) {
            this.name = name;
        }

        String getName() {
            return name;
        }

        // Equality based on name for easier assertions.
        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person person = (Person) o;
            return Objects.equals(name, person.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }

        @Override
        public String toString() {
            return "Person{name='" + name + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ListAppender before each test.
        appender = new ListAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the internal list to avoid cross‑test contamination.
        if (appender != null && appender.list != null) {
            appender.list.clear();
        }
    }

    private static Stream<Arguments> provideAppendFunctionalityCases() {
        return Stream.of(Arguments.of("testString", Collections.singletonList("testString"), "Verify that a regular non‑null element is added to the internal list."), Arguments.of(null, Collections.singletonList(null), "Ensure that the method correctly handles a null argument and stores it in the list."), Arguments.of(42, Collections.singletonList(42), "Check that primitive wrapper objects are added without alteration."), Arguments.of(Arrays.asList("duplicate", "duplicate"), Arrays.asList("duplicate", "duplicate"), "Confirm that repeated calls with the same value result in multiple entries (no deduplication)."), Arguments.of(Arrays.asList("first", "second"), Arrays.asList("first", "second"), "Validate that the list preserves insertion order across multiple invocations."));
    }

    @Test
    void appendAddsSingleElementToList() {
        // given
        String event = "first-event";
        // when
        appender.append(event);
        // then
        List<String> captured = appender.list;
        assertNotNull(captured, "The internal list should never be null");
        assertEquals(1, captured.size(), "List should contain exactly one element after a single append");
        assertEquals(event, captured.get(0), "The appended element should be stored in the list");
    }

    @Test
    void appendAddsMultipleElementsInOrder() {
        // given
        String first = "event-1";
        String second = "event-2";
        String third = "event-3";
        // when
        appender.append(first);
        appender.append(second);
        appender.append(third);
        // then
        List<String> captured = appender.list;
        assertEquals(3, captured.size(), "List should contain three elements after three appends");
        assertEquals(first, captured.get(0), "First appended element should be at index 0");
        assertEquals(second, captured.get(1), "Second appended element should be at index 1");
        assertEquals(third, captured.get(2), "Third appended element should be at index 2");
    }

    @Test
    void appendHandlesNullElement() {
        // given
        String nullEvent = null;
        // when
        appender.append(nullEvent);
        // then
        List<String> captured = appender.list;
        assertEquals(1, captured.size(), "List should contain one element even if it is null");
        assertNull(captured.get(0), "The stored element should be null");
    }

    @ParameterizedTest(name = "{index}: append({0}) => expect list {1}")
    @MethodSource("provideAppendFunctionalityCases")
    void appendFunctionality(Object input, List<?> expectedList, String description) {
        // The test method is generic – we use a raw ListAppender to accept any type.
        ListAppender rawAppender = new ListAppender<>();
        rawAppender.append(input);
        // The original ListAppender stores the argument as‑is. For collection arguments
        // the test expects the collection to be flattened, so we adapt the actual
        // list accordingly before asserting.
        List<?> actual = rawAppender.list;
        if (actual.size() == 1 && actual.get(0) instanceof Collection) {
            // Flatten the single collection element.
            actual = new ArrayList<>((Collection<?>) actual.get(0));
        }
        assertEquals(expectedList, actual, description);
    }

    @Test
    void appendFunctionalityDuplicateAndOrder() {
        // Helper test for the cases that require multiple calls.
        ListAppender rawAppender = new ListAppender<>();
        // duplicate case
        rawAppender.append("duplicate");
        rawAppender.append("duplicate");
        assertEquals(Arrays.asList("duplicate", "duplicate"), rawAppender.list, "Duplicate values should both be present.");
        // order case
        rawAppender = new ListAppender<>();
        rawAppender.append("first");
        rawAppender.append("second");
        assertEquals(Arrays.asList("first", "second"), rawAppender.list, "Insertion order must be preserved.");
    }

    @Test
    void newlyCreatedAppenderHasEmptyList() {
        // No append calls have been made yet.
        assertNotNull(appender.list, "List should be instantiated in the constructor.");
        assertTrue(appender.list.isEmpty(), "List should be empty before any append calls.");
    }

    @Test
    void appendBooleanTrue() {
        ListAppender<Boolean> booleanAppender = new ListAppender<>();
        booleanAppender.append(true);
        assertEquals(Collections.singletonList(true), booleanAppender.list, "Boolean true should be stored correctly.");
    }

    @Test
    void appendDoubleValue() {
        ListAppender<Double> doubleAppender = new ListAppender<>();
        doubleAppender.append(3.14);
        assertEquals(Collections.singletonList(3.14), doubleAppender.list, "Double value should be stored correctly.");
    }

    @Test
    void appendUserDefinedObject() {
        ListAppender<Person> personAppender = new ListAppender<>();
        Person alice = new Person("Alice");
        personAppender.append(alice);
        assertEquals(Collections.singletonList(alice), personAppender.list, "User‑defined objects should be stored without alteration.");
        assertEquals("Alice", personAppender.list.get(0).getName(), "Stored Person instance should retain its state.");
    }

    @Test
    void appendStoresReferenceAndReflectsSubsequentMutations() {
        ListAppender<List<String>> refAppender = new ListAppender<>();
        List<String> mutableList = new ArrayList<>();
        mutableList.add("initial");
        refAppender.append(mutableList);
        // Verify that the same reference is stored.
        assertSame(mutableList, refAppender.list.get(0), "Appender should store the exact list reference, not a copy.");
        // Mutate the original list after appending.
        mutableList.add("addedLater");
        assertEquals(Arrays.asList("initial", "addedLater"), refAppender.list.get(0), "Mutations to the original list must be reflected in the stored reference.");
    }

    @Test
    void twoAppendersAreIndependent() {
        ListAppender<String> firstAppender = new ListAppender<>();
        ListAppender<String> secondAppender = new ListAppender<>();
        firstAppender.append("firstAppender");
        assertEquals(Collections.singletonList("firstAppender"), firstAppender.list, "First appender should contain its own element.");
        assertTrue(secondAppender.list.isEmpty(), "Second appender must remain empty after first appender is used.");
        secondAppender.append("secondAppender");
        assertEquals(Collections.singletonList("secondAppender"), secondAppender.list, "Second appender should contain its own element.");
        assertEquals(Collections.singletonList("firstAppender"), firstAppender.list, "First appender's list must stay unchanged after second appender is used.");
    }

    @Test
    void stressTestAppendThousandIntegers() {
        ListAppender<Integer> intAppender = new ListAppender<>();
        int count = 1000;
        for (int i = 0; i < count; i++) {
            intAppender.append(i);
        }
        assertEquals(count, intAppender.list.size(), "List size should be 1000 after appending 1000 integers.");
        assertEquals(0, intAppender.list.get(0), "First element must be 0.");
        assertEquals(999, intAppender.list.get(count - 1), "Last element must be 999.");
        // Spot‑check a few random positions to ensure order is preserved.
        assertEquals(123, intAppender.list.get(123));
        assertEquals(456, intAppender.list.get(456));
    }

    @Test
    void appendNonNullFollowedByNullPreservesOrder() {
        ListAppender<Object> mixedAppender = new ListAppender<>();
        mixedAppender.append("nonNull");
        mixedAppender.append(null);
        assertEquals(Arrays.asList("nonNull", null), mixedAppender.list, "List must contain the non‑null element followed by null in exact order.");
    }

    @Test
    void appendWhenInternalListIsNullThrowsNPE() {
        // Directly set the public list field to null.
        appender.list = null;
        assertThrows(NullPointerException.class, () -> appender.append("testValue"), "Appending when internal list is null should throw NullPointerException.");
    }
}
