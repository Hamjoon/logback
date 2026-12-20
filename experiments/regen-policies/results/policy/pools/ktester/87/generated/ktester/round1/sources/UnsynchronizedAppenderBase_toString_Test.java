package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class UnsynchronizedAppenderBase_toString_Test {

    private TestAppender appender;

    /**
     * Simple concrete subclass used only for testing the {@code toString} implementation.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need real appending behaviour.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        appender = null;
    }

    @Test
    void toString_ShouldIncludeClassNameAndNullName_WhenNameNotSet() {
        // Given: a freshly created appender with no name assigned (default is null)
        // When
        String result = appender.toString();
        // Then
        String expectedPrefix = TestAppender.class.getName() + "[null]";
        assertEquals(expectedPrefix, result, "toString() should return the fully‑qualified class name followed by [null] when name is not set");
    }

    @Test
    void toString_ShouldIncludeClassNameAndSetName_WhenNameIsProvided() {
        // Given
        String expectedName = "myAppender";
        appender.setName(expectedName);
        // When
        String result = appender.toString();
        // Then
        String expected = TestAppender.class.getName() + "[" + expectedName + "]";
        assertEquals(expected, result, "toString() should return the fully‑qualified class name followed by the configured name in brackets");
    }

    /**
     * Parameterized test covering a variety of name values, including {@code null},
     * empty string, whitespace and typical identifiers.
     *
     * The expectation is always: fully‑qualified class name + '[' + name (or "null") + ']'.
     */
    @ParameterizedTest
    // supplies null and ""
    @NullAndEmptySource
    @ValueSource(strings = { "myAppender", " ", "Appender123" })
    void toString_ShouldFormatCorrectly_ForVariousNames(String name) {
        // Given: set the name only when it is non‑null (the default is null)
        if (name != null) {
            appender.setName(name);
        }
        // When
        String result = appender.toString();
        // Then
        String namePart = (name == null) ? "null" : name;
        String expected = TestAppender.class.getName() + "[" + namePart + "]";
        assertEquals(expected, result, () -> "toString() should format correctly for name='" + name + "'");
    }
}
