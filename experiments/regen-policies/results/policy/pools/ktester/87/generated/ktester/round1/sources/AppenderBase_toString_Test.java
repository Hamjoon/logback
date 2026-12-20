package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class AppenderBase_toString_Test {

    private TestAppender appender;

    /**
     * Simple concrete implementation of {@link AppenderBase} used only for testing.
     */
    private static class TestAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op: this appender is only used to test the {@code toString()} method.
        }
    }

    /**
     * Another concrete subclass used to verify that the runtime class name is part of the output.
     */
    private static class AnotherAppender extends AppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        appender = null;
    }

    /**
     * Provides a stream of name values together with a short description.
     * The expected string is built dynamically as:
     *   appender.getClass().getName() + "[" + name + "]"
     */
    private static Stream<Arguments> nameProvider() {
        // 1000 'A's
        String longName = "A".repeat(1000);
        return Stream.of(Arguments.of(null, "default null name (no explicit set)"), Arguments.of("MyAppender", "regular non‑null name"), Arguments.of("", "empty string name"), Arguments.of("  ", "name consisting of two whitespace characters"), Arguments.of("App-ender_123!@#", "name with mixed alphanumeric and special symbols"), Arguments.of("名前", "Unicode characters (Japanese)"), Arguments.of(longName, "very long name (1000 'A's)"));
    }

    @Test
    @DisplayName("toString() includes class name and set appender name")
    void toStringIncludesClassNameAndName() {
        // given
        String expectedName = "myAppender";
        appender.setName(expectedName);
        // when
        String result = appender.toString();
        // then
        String expectedPrefix = TestAppender.class.getName() + "[";
        assertTrue(result.startsWith(expectedPrefix), "Result should start with the fully qualified class name followed by '['");
        assertTrue(result.endsWith("]"), "Result should end with a closing bracket");
        assertTrue(result.contains(expectedName), "Result should contain the name that was set");
        // Full expected string for clarity
        String expectedFull = expectedPrefix + expectedName + "]";
        assertEquals(expectedFull, result, "toString() should match the exact expected format");
    }

    @Test
    @DisplayName("toString() works when appender name is not set (null)")
    void toStringHandlesNullName() {
        // given: name is left as null (default)
        // when
        String result = appender.toString();
        // then
        String expected = TestAppender.class.getName() + "[null]";
        assertEquals(expected, result, "When name is null, toString() should display 'null' inside the brackets");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("nameProvider")
    @DisplayName("toString() correctly embeds various name values")
    void toStringEmbedsVariousNames(String nameToSet, String description) {
        // given
        appender.setName(nameToSet);
        // when
        String result = appender.toString();
        // then
        String expected = TestAppender.class.getName() + "[" + nameToSet + "]";
        assertEquals(expected, result, () -> "toString() should embed the name correctly for case: " + description);
    }

    @Test
    @DisplayName("toString() reflects the most recent name when set twice")
    void toStringReflectsMostRecentName() {
        // given
        appender.setName("First");
        appender.setName("FinalName");
        // when
        String result = appender.toString();
        // then
        String expected = TestAppender.class.getName() + "[FinalName]";
        assertEquals(expected, result, "toString() must reflect the last value supplied to setName()");
    }

    @Test
    @DisplayName("toString() shows [null] after explicitly setting name to null")
    void toStringShowsNullAfterExplicitNullSet() {
        // given
        appender.setName("SomeName");
        // explicit null
        appender.setName(null);
        // when
        String result = appender.toString();
        // then
        String expected = TestAppender.class.getName() + "[null]";
        assertEquals(expected, result, "Explicitly setting name to null should result in '[null]' in the output");
    }

    @Test
    @DisplayName("toString() uses the runtime subclass name in the output")
    void toStringUsesRuntimeSubclassName() {
        // given
        AnotherAppender another = new AnotherAppender();
        String name = "Other";
        another.setName(name);
        // when
        String result = another.toString();
        // then
        String expected = AnotherAppender.class.getName() + "[" + name + "]";
        assertEquals(expected, result, "toString() must contain the fully‑qualified name of the actual subclass");
    }
}
