package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UnsynchronizedAppenderBase_getName_Test {

    private TestAppender appender;

    @Mock
    private Filter<Object> // used by filter‑related tests
    mockFilter;

    /**
     * Simple concrete implementation used only for testing the {@code getName()} method.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: not needed for the current tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the garbage collector and makes the intent clear.
        appender = null;
    }

    @Test
    @DisplayName("getName() returns null when the name has not been set")
    void getName_returnsNullWhenNotSet() {
        // Given: a freshly created appender with no name assigned (default state)
        // When
        String name = appender.getName();
        // Then
        assertNull(name, "Expected getName() to return null when no name has been set");
    }

    @Test
    @DisplayName("getName() returns the value previously set via setName(String)")
    void getName_returnsSetValue() {
        // Given
        String expectedName = "myTestAppender";
        appender.setName(expectedName);
        // When
        String actualName = appender.getName();
        // Then
        assertEquals(expectedName, actualName, "getName() should return the exact value that was set with setName()");
    }

    @Test
    @DisplayName("getName() reflects the latest value after being changed")
    void getName_reflectsLatestValueAfterChange() {
        appender.setName("First");
        appender.setName("AnotherName");
        assertEquals("AnotherName", appender.getName(), "getName() must return the most recent name set");
    }

    @Test
    @DisplayName("getName() returns empty string when set to \"\"")
    void getName_returnsEmptyString() {
        appender.setName("");
        assertEquals("", appender.getName(), "Empty string should be returned unchanged");
    }

    @Test
    @DisplayName("getName() returns whitespace string unchanged")
    void getName_returnsWhitespaceString() {
        String ws = "   ";
        appender.setName(ws);
        assertEquals(ws, appender.getName(), "Whitespace-only name should be preserved");
    }

    @Test
    @DisplayName("getName() supports Unicode characters")
    void getName_supportsUnicode() {
        String unicode = "ΔAppender";
        appender.setName(unicode);
        assertEquals(unicode, appender.getName(), "Unicode name should be returned unchanged");
    }

    @Test
    @DisplayName("getName() handles a very long string (10,000+ chars) without truncation")
    void getName_handlesVeryLongString() {
        // Build a 10,000‑character string consisting of 'a'
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longName = sb.toString();
        appender.setName(longName);
        assertEquals(longName, appender.getName(), "The long name should be stored and retrieved without alteration");
    }

    @Test
    @DisplayName("getName() retains the name after start() is called")
    void getName_retainsAfterStart() {
        appender.setName("StartName");
        // start does not modify the name
        appender.start();
        assertEquals("StartName", appender.getName(), "Name must remain unchanged after start()");
    }

    @Test
    @DisplayName("getName() retains the name after stop() is called")
    void getName_retainsAfterStop() {
        appender.setName("StopName");
        // normally start before stop
        appender.start();
        appender.stop();
        assertEquals("StopName", appender.getName(), "Name must remain unchanged after stop()");
    }

    @Test
    @DisplayName("getName() is unaffected by adding a filter")
    void getName_unaffectedByAddFilter() {
        appender.setName("FilterName");
        appender.addFilter(mockFilter);
        assertEquals("FilterName", appender.getName(), "Adding a filter must not change the appender's name");
    }

    @Test
    @DisplayName("getName() is unaffected by clearing all filters")
    void getName_unaffectedByClearAllFilters() {
        appender.setName("ClearName");
        appender.addFilter(mockFilter);
        appender.clearAllFilters();
        assertEquals("ClearName", appender.getName(), "Clearing filters must not change the appender's name");
    }

    @Test
    @DisplayName("getName() is idempotent when the same name is set repeatedly")
    void getName_idempotentMultipleSets() {
        appender.setName("Idempotent");
        appender.setName("Idempotent");
        appender.setName("Idempotent");
        assertEquals("Idempotent", appender.getName(), "Repeatedly setting the same name should leave getName() unchanged");
    }

    @Test
    @DisplayName("getName() returns a newly created String instance correctly")
    void getName_returnsNewStringInstance() {
        String newString = new String("NewString");
        appender.setName(newString);
        assertEquals("NewString", appender.getName(), "Name set with a new String instance should be returned correctly");
    }

    @Test
    @DisplayName("getName() returns the new value after resetting to null and then setting again")
    void getName_afterNullReset() {
        appender.setName(null);
        assertNull(appender.getName(), "After resetting to null, getName() should be null");
        appender.setName("AfterNull");
        assertEquals("AfterNull", appender.getName(), "After setting a non‑null name following a null reset, getName() must return the new name");
    }
}
