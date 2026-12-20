package ch.qos.logback.core.net;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setCharsetEncoding_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete test implementation of the abstract class.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for the test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure any background resources are released.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the test data defined in the JSON specification.
     *
     * @return a stream of arguments: (input, expected)
     */
    private static Stream<Arguments> charsetEncodingProvider() {
        return Stream.of(// Typical valid charset name
        Arguments.of("UTF-8", "UTF-8"), // Null value – no validation, should be stored as null
        Arguments.of((String) null, null), // Empty string – should be stored unchanged
        Arguments.of("", ""), // Another valid charset name
        Arguments.of("ISO-8859-1", "ISO-8859-1"), // Invalid charset name – still accepted because no validation occurs
        Arguments.of("Invalid-Charset-XYZ", "Invalid-Charset-XYZ"));
    }

    @Test
    void setCharsetEncoding_assignsValue() {
        // GIVEN
        String expected = "UTF-8";
        // WHEN
        appender.setCharsetEncoding(expected);
        // THEN
        assertEquals(expected, appender.getCharsetEncoding(), "The charsetEncoding property should be set to the supplied value.");
    }

    @Test
    void setCharsetEncoding_allowsNull() {
        // GIVEN
        String expected = null;
        // WHEN
        appender.setCharsetEncoding(expected);
        // THEN
        assertNull(appender.getCharsetEncoding(), "The charsetEncoding property should be null when set to null.");
    }

    /**
     * Parameterized test covering all JSON‑defined scenarios for
     * {@link SMTPAppenderBase#setCharsetEncoding(String)}.
     *
     * @param input    the value passed to {@code setCharsetEncoding}
     * @param expected the value that {@code getCharsetEncoding} should return
     */
    @ParameterizedTest(name = "[{index}] setCharsetEncoding(\"{0}\") ⇒ \"{1}\"")
    @MethodSource("charsetEncodingProvider")
    void setCharsetEncoding_behaviour(String input, String expected) {
        // WHEN
        appender.setCharsetEncoding(input);
        // THEN
        assertEquals(expected, appender.getCharsetEncoding(), "The charsetEncoding property should match the supplied value.");
    }
}