package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setCharsetEncoding_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for testing
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for testing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Provides the test data for {@link #setCharsetEncoding_assignsValueCorrectly(String, String)}.
     *
     * <p>
     * The data mirrors the cases described in the JSON specification:
     * <ul>
     *   <li>normal non‑null string</li>
     *   <li>null value</li>
     *   <li>empty string</li>
     *   <li>whitespace‑only string</li>
     *   <li>very long string (5,000 'A's)</li>
     *   <li>string with special characters</li>
     *   <li>Unicode characters</li>
     *   <li>string with leading/trailing whitespace</li>
     * </ul>
     * </p>
     */
    private static Stream<Arguments> charsetEncodingProvider() {
        String longString = "A".repeat(5000);
        String specialChars = "!@#$%^&*()_+-=[]{}|;':\\\",./<>?\"";
        return Stream.of(// typical non‑null charset
        Arguments.of("UTF-8", "UTF-8"), // null value – stored as null
        Arguments.of(null, null), // empty string
        Arguments.of("", ""), // whitespace‑only string
        Arguments.of("   ", "   "), // extremely long string
        Arguments.of(longString, longString), // special characters (including quotes and backslash)
        Arguments.of(specialChars, specialChars), // Unicode characters
        Arguments.of("漢字UTF-8", "漢字UTF-8"), // leading and trailing whitespace
        Arguments.of("  UTF-8  ", "  UTF-8  "));
    }

    @Test
    void setCharsetEncoding_assignsValueCorrectly() {
        // given
        String expectedEncoding = "UTF-8";
        // when
        appender.setCharsetEncoding(expectedEncoding);
        // then
        assertEquals(expectedEncoding, appender.getCharsetEncoding(), "The charsetEncoding field should be set to the value passed to setCharsetEncoding");
    }

    @Test
    void setCharsetEncoding_allowsNullValue() {
        // given
        String expectedEncoding = null;
        // when
        appender.setCharsetEncoding(expectedEncoding);
        // then
        assertNull(appender.getCharsetEncoding(), "The charsetEncoding field should be null when setCharsetEncoding is called with null");
    }

    /**
     * Verifies that a second call to {@code setCharsetEncoding} overwrites the
     * previous value, even when the first call supplied {@code null}.
     */
    @Test
    void setCharsetEncoding_overwritesPreviousValue() {
        // first call with null
        appender.setCharsetEncoding(null);
        assertNull(appender.getCharsetEncoding(), "After first call with null, charsetEncoding should be null");
        // second call with a valid value
        appender.setCharsetEncoding("UTF-8");
        assertEquals("UTF-8", appender.getCharsetEncoding(), "The second call should overwrite the previous null value");
    }
}