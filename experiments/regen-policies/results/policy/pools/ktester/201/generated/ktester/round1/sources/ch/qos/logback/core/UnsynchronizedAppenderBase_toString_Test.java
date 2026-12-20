package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class UnsynchronizedAppenderBase_toString_Test {

    private TestAppender appender;

    /**
     * Minimal concrete implementation of the abstract {@link UnsynchronizedAppenderBase}
     * used only for exercising the {@code toString()} method.
     */
    private static class TestAppender extends UnsynchronizedAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need actual appending logic.
        }
    }

    /**
     * A concrete subclass placed in a different package (simulated by a static
     * inner class). The test ensures that {@code toString()} uses the actual
     * runtime class name, not the abstract base class name.
     */
    private static class ConcreteAppender extends UnsynchronizedAppenderBase<String> {

        @Override
        protected void append(String eventObject) {
            // No‑op for testing.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        appender = null;
    }

    /**
     * Provides a set of name values together with the expected string
     * representation produced by {@link UnsynchronizedAppenderBase#toString()}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> nameProvider() {
        return Stream.of(// empty string – brackets should be empty
        org.junit.jupiter.params.provider.Arguments.of("", TestAppender.class.getName() + "[]"), // whitespace – brackets should contain the spaces
        org.junit.jupiter.params.provider.Arguments.of("   ", TestAppender.class.getName() + "[   ]"), // special punctuation characters
        org.junit.jupiter.params.provider.Arguments.of("!@#$%^&*()", TestAppender.class.getName() + "[!@#$%^&*()]"), // Unicode characters (Chinese)
        org.junit.jupiter.params.provider.Arguments.of("测试", TestAppender.class.getName() + "[测试]"), // very long name (1000 'a's) – we only check prefix/suffix and length
        org.junit.jupiter.params.provider.Arguments.of("a".repeat(1000), TestAppender.class.getName() + "[" + "a".repeat(1000) + "]"));
    }

    @Test
    void toString_includesClassNameAndName_whenNameIsSet() {
        // given
        String expectedName = "myAppender";
        appender.setName(expectedName);
        // when
        String result = appender.toString();
        // then
        String expectedPrefix = TestAppender.class.getName() + "[";
        assertTrue(result.startsWith(expectedPrefix), "Result should start with the fully‑qualified class name and '['");
        assertTrue(result.endsWith("]"), "Result should end with ']'");
        assertTrue(result.contains(expectedName), "Result should contain the name that was set");
    }

    @Test
    void toString_handlesNullNameGracefully() {
        // given: no name is set (default is null)
        // when
        String result = appender.toString();
        // then
        String expected = TestAppender.class.getName() + "[null]";
        assertEquals(expected, result, "When name is null, toString should produce className[null]");
    }

    @Test
    void toString_afterStartAndStopDoesNotChangeOutput() {
        // given
        String name = "LifecycleTest";
        appender.setName(name);
        appender.start();
        appender.stop();
        // when
        String result = appender.toString();
        // then
        String expected = TestAppender.class.getName() + "[" + name + "]";
        assertEquals(expected, result, "Lifecycle operations must not affect toString output");
    }

    @Test
    void toString_reflectsLatestNameAfterChange() {
        // given
        appender.setName("Initial");
        appender.setName("FinalName");
        // when
        String result = appender.toString();
        // then
        String expected = TestAppender.class.getName() + "[FinalName]";
        assertEquals(expected, result, "toString should reflect the most recent name set via setName()");
    }

    @ParameterizedTest(name = "toString with name \"{0}\"")
    @MethodSource("nameProvider")
    void toString_variousNames(String name, String expected) {
        // given
        appender.setName(name);
        // when
        String result = appender.toString();
        // then
        assertEquals(expected, result, () -> "toString should produce expected format for name: \"" + name + "\"");
    }

    @Test
    void toString_inConcreteSubclassUsesSubclassName() {
        // given
        ConcreteAppender ca = new ConcreteAppender();
        String subName = "SubName";
        ca.setName(subName);
        // when
        String result = ca.toString();
        // then
        String expected = ConcreteAppender.class.getName() + "[" + subName + "]";
        assertEquals(expected, result, "Concrete subclass should report its own fully‑qualified class name");
    }
}
