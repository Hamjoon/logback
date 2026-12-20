package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.stream.Stream;
import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setCharsetEncoding_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used only for testing the protected fields / getters.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op for test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not needed for this test
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a fresh appender before each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped and dereferenced after each test.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Provides a stream of arguments: the charset string to set and the expected
     * value returned by {@code getCharsetEncoding()}.
     */
    private static Stream<Arguments> charsetProvider() {
        // 1. typical non‑empty string
        // 2. empty string
        // 3. whitespace‑only string
        // 4. very long string (5000 'a's)
        // 5. string containing control characters
        // 6. Unicode (non‑ASCII) characters
        String longString = String.join("", Collections.nCopies(5000, "a"));
        String controlChars = "UTF-8\n\r\t";
        return Stream.of(Arguments.of("UTF-8", "UTF-8"), Arguments.of("", ""), Arguments.of("   ", "   "), Arguments.of(longString, longString), Arguments.of(controlChars, controlChars), Arguments.of("字符集", "字符集"));
    }

    @Test
    @DisplayName("setCharsetEncoding should store the provided charset and be retrievable via getCharsetEncoding")
    void testSetCharsetEncoding() {
        // Given
        String expected = "UTF-8";
        // When
        appender.setCharsetEncoding(expected);
        // Then
        assertEquals(expected, appender.getCharsetEncoding(), "The charset encoding set via setCharsetEncoding must be returned by getCharsetEncoding");
    }

    @Test
    @DisplayName("setCharsetEncoding should accept null without throwing")
    void testSetCharsetEncodingWithNull() {
        // When / Then
        assertDoesNotThrow(() -> appender.setCharsetEncoding(null), "Setting a null charset encoding should not throw an exception");
        assertNull(appender.getCharsetEncoding(), "When null is set, getCharsetEncoding should return null");
    }

    @ParameterizedTest(name = "setCharsetEncoding(''{0}'') should be returned unchanged")
    @MethodSource("charsetProvider")
    @DisplayName("Various charset strings are stored and retrieved unchanged")
    void testSetCharsetEncodingVarious(String input, String expected) {
        // When
        appender.setCharsetEncoding(input);
        // Then
        assertEquals(expected, appender.getCharsetEncoding(), () -> "Expected charset '" + expected + "' after setting '" + input + "'");
    }

    @Test
    @DisplayName("A later call overwrites the previously stored charset")
    void testOverwriteCharset() {
        // First set
        appender.setCharsetEncoding("UTF-8");
        assertEquals("UTF-8", appender.getCharsetEncoding(), "Initial charset should be 'UTF-8'");
        // Overwrite with a different value
        appender.setCharsetEncoding("ISO-8859-1");
        assertEquals("ISO-8859-1", appender.getCharsetEncoding(), "After overwriting, charset should be 'ISO-8859-1'");
    }

    @Test
    @DisplayName("Setting the same charset twice does not change the stored reference")
    void testIdempotentSetSameValue() {
        // First set
        appender.setCharsetEncoding("UTF-8");
        String firstReference = appender.getCharsetEncoding();
        // Second set with the identical string literal
        appender.setCharsetEncoding("UTF-8");
        String secondReference = appender.getCharsetEncoding();
        // The returned string should be the same object (reference equality)
        assertSame(firstReference, secondReference, "Setting the same charset value twice should retain the same String reference");
    }
}