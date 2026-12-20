package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.Layout;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSubject_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        TestSMTPAppender() {
            // Use default discriminator to avoid NPEs in the base class
            this.discriminator = new DefaultDiscriminator<>();
        }

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for this test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for setSubject tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for setSubject tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for this test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test (good practice,
        // though stop() is a no‑op for the minimal implementation).
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Provides a wide range of subject strings, including normal, empty,
     * whitespace‑preserving, multiline, Unicode, placeholder‑like, very long,
     * and strings containing a null character.
     */
    private static Stream<Arguments> subjectProvider() {
        // Very long string (5 000 characters) to test large inputs.
        String longString = "A".repeat(5_000);
        // String with an embedded null character (U+0000).
        String nullCharString = "SubjectWith\u0000NullChar";
        return Stream.of(// Normal non‑empty subject.
        Arguments.of("Test Subject", "Test Subject"), // Empty string – should be stored unchanged.
        Arguments.of("", ""), // Null input – should result in a null subject.
        Arguments.of(null, null), // Leading/trailing whitespace must be preserved.
        Arguments.of("   leading and trailing spaces   ", "   leading and trailing spaces   "), // New‑line characters inside the subject.
        Arguments.of("\nNewLine\nInSubject\n", "\nNewLine\nInSubject\n"), // Unicode characters and emojis.
        Arguments.of("特殊字符测试🚀🌟", "特殊字符测试🚀🌟"), // Characters that look like pattern placeholders.
        Arguments.of("SubjectWith%Placeholder%And$Variables", "SubjectWith%Placeholder%And$Variables"), // Very long string (several kilobytes).
        Arguments.of(longString, longString), // Embedded null character.
        Arguments.of(nullCharString, nullCharString));
    }

    @Test
    void setSubject_shouldStoreProvidedString() {
        // GIVEN
        String expectedSubject = "Test Subject";
        // WHEN
        appender.setSubject(expectedSubject);
        // THEN
        assertEquals(expectedSubject, appender.getSubject(), "The subject returned by getSubject() must match the value set via setSubject()");
    }

    @Test
    void setSubject_withNull_shouldStoreNull() {
        // GIVEN
        String expectedSubject = null;
        // WHEN
        appender.setSubject(expectedSubject);
        // THEN
        assertNull(appender.getSubject(), "Calling setSubject(null) should result in getSubject() returning null");
    }

    @ParameterizedTest(name = "[{index}] setSubject(''{0}'') should be stored unchanged")
    @MethodSource("subjectProvider")
    void setSubject_variousInputs_shouldStoreExactValue(String input, String expected) {
        // WHEN
        appender.setSubject(input);
        // THEN
        assertEquals(expected, appender.getSubject(), "Subject should be stored exactly as provided");
    }

    /**
     * Verifies that a subsequent call to {@code setSubject} overwrites the
     * previously stored value.
     */
    @Test
    void setSubject_multipleCalls_overwritesPrevious() {
        // GIVEN
        String first = "First Subject";
        String second = "Second Subject";
        // WHEN
        appender.setSubject(first);
        appender.setSubject(second);
        // THEN
        assertEquals(second, appender.getSubject(), "Second call should overwrite the first value");
    }
}