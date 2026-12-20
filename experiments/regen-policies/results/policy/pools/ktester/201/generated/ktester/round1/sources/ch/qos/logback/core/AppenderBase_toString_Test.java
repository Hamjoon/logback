package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class AppenderBase_toString_Test {

    private TestAppender appender;

    /**
     * Simple concrete subclass used only for testing the {@code toString()} implementation.
     */
    private static class TestAppender extends AppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: not needed for the toString tests
        }
    }

    /**
     * Another concrete subclass used to verify that the runtime class name is used.
     */
    private static class DerivedAppender extends AppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests.
        appender = null;
    }

    /**
     * Supplies a stream of arguments: (name to set, expected string representation,
     * description) for the {@link #toString_variousNames(String, String)} test.
     */
    private static Stream<Arguments> nameProvider() {
        // 100 characters
        String longName = "a".repeat(100);
        return Stream.of(// empty string
        Arguments.of("", TestAppender.class.getName() + "[]", "Empty string should result in empty brackets"), // Unicode & special characters
        Arguments.of("spécial_字符!@#", TestAppender.class.getName() + "[spécial_字符!@#]", "Unicode and special characters must be preserved"), // whitespace only
        Arguments.of("   ", TestAppender.class.getName() + "[   ]", "Whitespace should be kept inside the brackets"), // name containing square brackets
        Arguments.of("[inner]", TestAppender.class.getName() + "[[inner]]", "Square brackets inside the name are not escaped"), // explicit null after a previous value
        Arguments.of(null, TestAppender.class.getName() + "[null]", "Explicit null should be rendered as the literal \"null\""), // long string (100 'a')
        Arguments.of(longName, TestAppender.class.getName() + "[" + longName + "]", "Long names must not be truncated"), // name containing a newline character
        Arguments.of("\n", TestAppender.class.getName() + "[\n]", "Newline characters are preserved inside the brackets"));
    }

    @Test
    void toString_withExplicitName_returnsClassNameAndName() {
        // given
        String expectedName = "myAppender";
        appender.setName(expectedName);
        // when
        String result = appender.toString();
        // then
        String expected = TestAppender.class.getName() + "[" + expectedName + "]";
        assertEquals(expected, result, "toString() should include the concrete class name and the configured appender name");
    }

    @Test
    void toString_withoutName_returnsClassNameAndNull() {
        // given: no name is set, the default value is null
        // when
        String result = appender.toString();
        // then
        String expected = TestAppender.class.getName() + "[null]";
        assertEquals(expected, result, "toString() should include the concrete class name and the literal \"null\" when name is not set");
    }

    @Test
    void toString_usingDerivedSubclass_usesRuntimeClassName() {
        // given
        DerivedAppender derived = new DerivedAppender();
        derived.setName("Derived");
        // when
        String result = derived.toString();
        // then
        String expected = DerivedAppender.class.getName() + "[Derived]";
        assertEquals(expected, result, "toString() must use the actual runtime class name, not the abstract base name");
    }

    @Test
    void toString_usingAnonymousSubclass_includesSyntheticName() {
        // given: an anonymous subclass of AppenderBase
        AppenderBase<Object> anonymous = new AppenderBase<>() {

            @Override
            protected void append(Object eventObject) {
                // No‑op
            }
        };
        anonymous.setName("Anon");
        // when
        String result = anonymous.toString();
        // then
        String expected = anonymous.getClass().getName() + "[Anon]";
        assertEquals(expected, result, "Anonymous subclass should expose its synthetic class name (e.g., AppenderBase$1)");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("nameProvider")
    void toString_variousNames(String nameToSet, String expected, String description) {
        // given
        if (nameToSet != null) {
            appender.setName(nameToSet);
        } else {
            // set a non‑null value first, then explicitly set null to hit the "explicit null" case
            appender.setName("temp");
            appender.setName(null);
        }
        // when
        String result = appender.toString();
        // then
        assertEquals(expected, result, description);
    }
}