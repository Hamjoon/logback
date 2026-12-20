package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class UnsynchronizedAppenderBase_getName_Test {

    private TestAppender appender;

    /**
     * Simple concrete implementation used only for testing the base class behavior.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Provides a stream of name values together with the expected result
     * of {@code getName()} after the value has been set.
     */
    private static Stream<Arguments> nameValuesProvider() {
        return Stream.of(// regular non‑empty name
        Arguments.of("MyAppender", "MyAppender"), // empty string – should be returned unchanged
        Arguments.of("", ""), // whitespace only – should be returned unchanged
        Arguments.of("   ", "   "), // special punctuation characters
        Arguments.of("!@#$%^&*()_+|", "!@#$%^&*()_+|"), // Unicode characters + emoji
        Arguments.of("测试🚀", "测试🚀"), // very long string (10 000 'a's)
        Arguments.of("a".repeat(10_000), "a".repeat(10_000)), // explicit null – getName() must return null
        Arguments.of(null, null));
    }

    @Test
    @DisplayName("getName() returns null when the name has not been set")
    void getNameReturnsNullByDefault() {
        // given – appender instantiated in @BeforeEach, name not set
        // when
        String name = appender.getName();
        // then
        assertNull(name, "Expected name to be null before it is set");
    }

    @Test
    @DisplayName("getName() returns the value previously set via setName(String)")
    void getNameReturnsSetValue() {
        // given
        String expectedName = "myAppender";
        appender.setName(expectedName);
        // when
        String actualName = appender.getName();
        // then
        assertEquals(expectedName, actualName, "getName() should return the name that was set via setName()");
    }

    @ParameterizedTest(name = "setName({0}) → getName() == {1}")
    @MethodSource("nameValuesProvider")
    @DisplayName("setName()/getName() works for a range of input values")
    void setNameAndGetNameVariousValues(String input, String expected) {
        // given
        appender.setName(input);
        // when
        String actual = appender.getName();
        // then
        assertEquals(expected, actual, () -> "After setName(\"" + input + "\") getName() should return " + (expected == null ? "null" : "\"" + expected + "\""));
    }

    @Test
    @DisplayName("Over‑writing the name returns the most recent value")
    void overwriteNameReturnsLatest() {
        // given
        appender.setName("First");
        appender.setName("Second");
        // when
        String actual = appender.getName();
        // then
        assertEquals("Second", actual, "The name should reflect the last value set via setName()");
    }

    @Test
    @DisplayName("Setting name to null after a non‑null value results in null")
    void setNameNullAfterNonNull() {
        // given
        appender.setName("Temp");
        appender.setName(null);
        // when
        String actual = appender.getName();
        // then
        assertNull(actual, "After setName(null) the name should be null");
    }

    @Test
    @DisplayName("Setting name to empty string after a non‑empty value returns empty string")
    void setNameEmptyAfterNonEmpty() {
        // given
        appender.setName("NotEmpty");
        appender.setName("");
        // when
        String actual = appender.getName();
        // then
        assertEquals("", actual, "After setName(\"\") the name should be the empty string");
    }

    @Test
    @DisplayName("Lifecycle methods start() / stop() do not modify the name")
    void lifecycleMethodsDoNotChangeName() {
        // given
        String expected = "StartedAppender";
        appender.setName(expected);
        // start may perform internal checks but must not alter name
        appender.start();
        // stop also must leave the name untouched
        appender.stop();
        // when
        String actual = appender.getName();
        // then
        assertEquals(expected, actual, "Calling start() and stop() must not change the name");
    }

    @Test
    @DisplayName("Name remains unchanged after start() only")
    void nameUnchangedAfterStart() {
        // given
        String expected = "OnlyStart";
        appender.setName(expected);
        appender.start();
        // when
        String actual = appender.getName();
        // then
        assertEquals(expected, actual, "Calling start() must not modify the name");
    }

    @Test
    @DisplayName("Name remains unchanged after stop() only")
    void nameUnchangedAfterStop() {
        // given
        String expected = "OnlyStop";
        appender.setName(expected);
        appender.stop();
        // when
        String actual = appender.getName();
        // then
        assertEquals(expected, actual, "Calling stop() must not modify the name");
    }
}
