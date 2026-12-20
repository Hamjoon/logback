package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getCharsetEncoding_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete implementation of the abstract {@link SMTPAppenderBase} used for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op for this test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not needed for charset tests
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // not needed for charset tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op for this test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the GC in larger test suites.
        appender = null;
    }

    /**
     * Provides test data where the setter is called exactly once.
     *
     * Each argument consists of:
     *   1. A description (used as the test name).
     *   2. The value passed to {@code setCharsetEncoding}.
     *   3. The expected value returned by {@code getCharsetEncoding}.
     */
    private static Stream<Arguments> provideSingleSetValues() {
        return Stream.of(Arguments.of("Set to a typical charset name (ISO-8859-1)", "ISO-8859-1", "ISO-8859-1"), Arguments.of("Set to another valid charset name (US-ASCII)", "US-ASCII", "US-ASCII"), Arguments.of("Set to null – getter should return null", null, null), Arguments.of("Set to empty string – getter should return empty string", "", ""), Arguments.of("Set to whitespace only – getter should preserve whitespace", "   ", "   "), Arguments.of("Set to lower‑case name – case is preserved", "utf-8", "utf-8"));
    }

    /**
     * Provides test data for scenarios where {@code setCharsetEncoding}
     * is invoked multiple times. The last invocation determines the
     * expected result.
     *
     * Each argument consists of:
     *   1. A description.
     *   2. A list of values to set in order.
     *   3. The expected final value.
     */
    private static Stream<Arguments> provideMultipleSetValues() {
        return Stream.of(Arguments.of("Two successive calls – last value wins", Arrays.asList("UTF-16", "UTF-32"), "UTF-32"));
    }

    @Test
    @DisplayName("Default charset encoding should be UTF-8")
    void defaultCharsetEncodingIsUtf8() {
        // Given – a freshly constructed appender (handled in @BeforeEach)
        // When
        String charset = appender.getCharsetEncoding();
        // Then
        assertEquals("UTF-8", charset, "The default charset encoding defined in SMTPAppenderBase should be UTF-8");
    }

    @Test
    @DisplayName("Setter should update the charset encoding")
    void setCharsetEncodingUpdatesValue() {
        // Given
        String newEncoding = "ISO-8859-1";
        // When
        appender.setCharsetEncoding(newEncoding);
        String charset = appender.getCharsetEncoding();
        // Then
        assertEquals(newEncoding, charset, "After calling setCharsetEncoding, getCharsetEncoding should return the new value");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideSingleSetValues")
    void getCharsetEncodingAfterSingleSet(String description, String setValue, String expected) {
        // When
        appender.setCharsetEncoding(setValue);
        String actual = appender.getCharsetEncoding();
        // Then
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideMultipleSetValues")
    void getCharsetEncodingAfterMultipleSets(String description, List<String> setValues, String expected) {
        // Apply each value sequentially.
        setValues.forEach(appender::setCharsetEncoding);
        // Verify that the getter reflects the last value.
        assertEquals(expected, appender.getCharsetEncoding(), description);
    }
}