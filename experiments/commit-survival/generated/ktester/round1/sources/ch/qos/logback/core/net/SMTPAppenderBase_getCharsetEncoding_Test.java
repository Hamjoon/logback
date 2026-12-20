package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getCharsetEncoding_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass that provides no‑op implementations for the abstract methods.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for these tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for these tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a fresh appender for each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender in case start() was invoked in future extensions.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Provides a stream of arguments where each argument consists of:
     *   - the value passed to {@code setCharsetEncoding}
     *   - the expected result from {@code getCharsetEncoding}
     *
     * The data mirrors the JSON test cases.
     */
    private static Stream<Arguments> charsetEncodingProvider() {
        // Very long string (1,000 'A' characters)
        String longString = "A".repeat(1000);
        return Stream.of(// Normal update
        Arguments.of("ISO-8859-1", "ISO-8859-1"), // Null handling – the setter does not guard against null
        Arguments.of(null, null), // Empty string
        Arguments.of("", ""), // Whitespace string (three spaces)
        Arguments.of("   ", "   "), // Less common but valid charset
        Arguments.of("UTF-16LE", "UTF-16LE"), // Leading/trailing spaces preserved
        Arguments.of("  ISO-2022-JP  ", "  ISO-2022-JP  "), // Single‑character string
        Arguments.of("X", "X"), // Very long string
        Arguments.of(longString, longString));
    }

    @Test
    void defaultCharsetEncoding_isUTF8() {
        // Given: a newly constructed appender (setup in @BeforeEach)
        // When: retrieving the charset encoding
        String charset = appender.getCharsetEncoding();
        // Then: it should be the default value defined in the class
        assertEquals("UTF-8", charset, "The default charset encoding should be UTF-8 as defined by SMTPAppenderBase.");
    }

    @Test
    void setCharsetEncoding_updatesValue() {
        // Given: a newly constructed appender
        String newEncoding = "ISO-8859-1";
        // When: setting a new charset encoding
        appender.setCharsetEncoding(newEncoding);
        // Then: getCharsetEncoding should return the newly set value
        assertEquals(newEncoding, appender.getCharsetEncoding(), "After calling setCharsetEncoding, the getter should return the updated value.");
    }

    @ParameterizedTest(name = "setCharsetEncoding(\"{0}\") → getCharsetEncoding() == \"{1}\"")
    @MethodSource("charsetEncodingProvider")
    void setCharsetEncoding_variousValues_updatesCorrectly(String input, String expected) {
        // When: setting the charset encoding (input may be null)
        appender.setCharsetEncoding(input);
        // Then: the getter must return exactly what was set
        assertEquals(expected, appender.getCharsetEncoding(), () -> "After setCharsetEncoding(\"" + input + "\") the getter returned an unexpected value.");
    }

    @Test
    void setCharsetEncoding_overwritesPreviousValue() {
        // Given: an initial charset
        appender.setCharsetEncoding("UTF-8");
        // When: we set a new charset
        appender.setCharsetEncoding("US-ASCII");
        // Then: the latest value wins
        assertEquals("US-ASCII", appender.getCharsetEncoding(), "The second call to setCharsetEncoding should overwrite the previous value.");
    }
}