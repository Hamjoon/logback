package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.stream.Stream;
import java.lang.reflect.InvocationTargetException;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ListAppender_append_Test {

    /**
     * Instance under test – a ListAppender that works with {@link String} values.
     */
    private ListAppender<String> appender;

    /**
     * Separate instance for generic‑type (Integer) tests.
     */
    private ListAppender<Integer> intAppender;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances before each test to guarantee isolation.
        appender = new ListAppender<>();
        intAppender = new ListAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly necessary but
        // demonstrates good cleanup practice.
        appender = null;
    }

    static Stream<Arguments> basicAppendProvider() {
        return Stream.of(Arguments.of("firstElement", 1, "firstElement"), Arguments.of(null, 1, null));
    }

    @Test
    @DisplayName("append(E) adds the element to the internal list")
    void testAppendAddsElement() {
        // Given: a fresh ListAppender and a sample element.
        String element = "sample-event";
        // When: the element is appended.
        appender.append(element);
        // Then: the internal list should contain exactly that element.
        List<String> internalList = appender.list;
        assertNotNull(internalList, "The internal list should never be null");
        assertEquals(1, internalList.size(), "List size should be 1 after a single append");
        assertEquals(element, internalList.get(0), "The stored element should match the appended value");
    }

    @Test
    @DisplayName("list is initially empty")
    void testListInitiallyEmpty() {
        // Given: a freshly created ListAppender (handled by @BeforeEach).
        // Then: its list must be empty.
        assertTrue(appender.list.isEmpty(), "New ListAppender should start with an empty list");
    }

    @Test
    @DisplayName("Appending a non‑null element adds it to the internal list")
    void testAppendAddsNonNullElement() {
        String element = "firstElement";
        appender.append(element);
        List<String> internalList = appender.list;
        assertNotNull(internalList);
        assertEquals(1, internalList.size());
        assertEquals(element, internalList.get(0));
    }

    @Test
    @DisplayName("Appending null stores a null entry")
    void testAppendAddsNullElement() {
        appender.append(null);
        List<String> internalList = appender.list;
        assertEquals(1, internalList.size());
        assertNull(internalList.get(0));
    }

    @Test
    @DisplayName("Appending several elements preserves insertion order")
    void testAppendMultipleElementsPreserveOrder() {
        String[] elements = { "first", "second", "third" };
        for (String e : elements) {
            appender.append(e);
        }
        List<String> internalList = appender.list;
        assertEquals(3, internalList.size());
        assertArrayEquals(elements, internalList.toArray());
    }

    @Test
    @DisplayName("Fresh ListAppender with a single element")
    void testAppendSingleElementFreshAppender() {
        appender.append("initial");
        assertEquals(1, appender.list.size());
        assertEquals("initial", appender.list.get(0));
    }

    @Test
    @DisplayName("Sequential appends update the same list instance")
    void testAppendTwoElementsSequentially() {
        appender.append("a");
        assertEquals(1, appender.list.size());
        assertEquals("a", appender.list.get(0));
        appender.append("b");
        assertEquals(2, appender.list.size());
        assertEquals("b", appender.list.get(1));
    }

    @Test
    @DisplayName("doAppend before start() does NOT add the element")
    void testDoAppendIgnoredBeforeStart() {
        // doAppend should ignore the event because the appender is not started.
        appender.doAppend("event1");
        assertTrue(appender.list.isEmpty(), "List should remain empty when doAppend is called before start()");
    }

    @Test
    @DisplayName("doAppend after start() delegates to append")
    void testDoAppendAddsAfterStart() {
        // marks the appender as started
        appender.start();
        appender.doAppend("event2");
        assertEquals(1, appender.list.size());
        assertEquals("event2", appender.list.get(0));
    }

    @Test
    @DisplayName("Appending duplicate values creates distinct entries")
    void testAppendDuplicateElements() {
        appender.append("dup");
        appender.append("dup");
        assertEquals(2, appender.list.size());
        assertEquals("dup", appender.list.get(0));
        assertEquals("dup", appender.list.get(1));
    }

    @Test
    @DisplayName("Appending 1,000 distinct elements")
    void testAppendLargeVolume() {
        int count = 1000;
        for (int i = 0; i < count; i++) {
            appender.append(String.valueOf(i));
        }
        assertEquals(count, appender.list.size());
        assertEquals("0", appender.list.get(0));
        assertEquals(String.valueOf(count - 1), appender.list.get(count - 1));
    }

    @Test
    @DisplayName("ListAppender<Integer> stores Integer values correctly")
    void testAppendIntegerGeneric() {
        intAppender.append(42);
        assertEquals(1, intAppender.list.size());
        assertEquals(Integer.valueOf(42), intAppender.list.get(0));
    }

    @Test
    @DisplayName("External clear() on the public list removes prior entries")
    void testExternalListClearImpact() {
        appender.append("first");
        assertEquals(1, appender.list.size());
        // External mutation: clear the list
        appender.list.clear();
        assertTrue(appender.list.isEmpty(), "List should be empty after external clear");
        // Subsequent append should work on the now‑empty list
        appender.append("second");
        assertEquals(1, appender.list.size());
        assertEquals("second", appender.list.get(0));
    }

    @Test
    @DisplayName("Appending when internal list is null throws NullPointerException")
    void testAppendWhenInternalListNullThrowsNPE() throws Exception {
        // Break the internal list deliberately
        appender.list = null;
        // Use reflection to call the protected append method directly,
        // because calling doAppend would also perform the start‑check.
        Method appendMethod = ListAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);
        InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> appendMethod.invoke(appender, "anyValue"), "InvocationTargetException expected because the underlying cause is NPE");
        assertTrue(ite.getCause() instanceof NullPointerException, "Cause should be NullPointerException when internal list is null");
    }

    @ParameterizedTest(name = "{index} => element={0}, expectedSize={1}")
    @MethodSource("basicAppendProvider")
    @DisplayName("Parameterized basic append scenarios")
    void testAppendParameterized(String element, int expectedSize, String expectedFirst) {
        appender.append(element);
        assertEquals(expectedSize, appender.list.size());
        assertEquals(expectedFirst, appender.list.get(0));
    }
}
