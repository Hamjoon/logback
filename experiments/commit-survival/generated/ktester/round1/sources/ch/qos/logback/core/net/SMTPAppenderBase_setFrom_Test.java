package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.OptionHelper;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.List;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setFrom_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used only for testing the non‑abstract behaviour.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for tests
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for setFrom tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for setFrom tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // The base class expects a non‑null layout for start(), but start() is not
        // needed for the setFrom tests, so we keep the appender stopped.
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            // ensure any resources are released if start() was called in future tests
            appender.stop();
        }
    }

    /**
     * Supplies the arguments for {@link #setFromSingleCall_ShouldStoreExactValue}.
     */
    private static Stream<Arguments> singleCallProvider() {
        return Stream.of(// standard address
        Arguments.of("sender@example.com", "sender@example.com"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null), // whitespace‑only
        Arguments.of("   ", "   "), // leading/trailing whitespace (no trimming)
        Arguments.of("  sender@example.com  ", "  sender@example.com  "), // comma‑separated addresses (treated as opaque string)
        Arguments.of("first@example.com,second@example.com", "first@example.com,second@example.com"), // Unicode characters
        Arguments.of("用户@例子.公司", "用户@例子.公司"), // embedded newline
        Arguments.of("attacker@example.com\nBCC: victim@example.com", "attacker@example.com\nBCC: victim@example.com"), // carriage‑return + line‑feed
        Arguments.of("a@b.c\r\n", "a@b.c\r\n"), // zero‑width space (U+200B)
        Arguments.of("a@b.c\u200B", "a@b.c\u200B"));
    }

    /**
     * Supplies the arguments for {@link #setFromMultipleCalls_ShouldOverwritePreviousValues}.
     */
    private static Stream<Arguments> multipleCallsProvider() {
        return Stream.of(// overwrite with a second distinct value
        Arguments.of(List.of("first@example.com", "second@example.com"), "second@example.com"), // whitespace overwrites a previous address
        Arguments.of(List.of("a@b.c", "   "), "   "), // empty string overwrites a previous address
        Arguments.of(List.of("x@x.x", ""), ""), // repeated identical assignments – value stays the same
        Arguments.of(List.of("x@x.x", "x@x.x"), "x@x.x"), // three calls, last one wins
        Arguments.of(List.of("a@b.c", "a@b.c", "b@c.d"), "b@c.d"), // null overwrites previous non‑null value
        Arguments.of(List.of("a@b.c", null), null), // null after several redundant assignments
        Arguments.of(List.of("a@b.c", "a@b.c", null), null), // three identical non‑null values
        Arguments.of(List.of("x@x.x", "x@x.x", "x@x.x"), "x@x.x"), // whitespace added later replaces trimmed version
        Arguments.of(List.of("a@b.c", "a@b.c", "   a@b.c   "), "   a@b.c   "), // carriage‑return/line‑feed as second value
        Arguments.of(List.of("a@b.c", "a@b.c\r\n"), "a@b.c\r\n"), // zero‑width space as second value
        Arguments.of(List.of("a@b.c", "a@b.c\u200B"), "a@b.c\u200B"));
    }

    @Test
    void setFromShouldStoreProvidedValue() {
        // GIVEN
        String expectedFrom = "sender@example.com";
        // WHEN
        appender.setFrom(expectedFrom);
        // THEN
        assertEquals(expectedFrom, appender.getFrom(), "The value passed to setFrom should be returned by getFrom");
    }

    @Test
    void setFromShouldAcceptNullValue() {
        // GIVEN
        String expectedFrom = null;
        // WHEN
        appender.setFrom(expectedFrom);
        // THEN
        assertNull(appender.getFrom(), "getFrom should return null when setFrom is called with null");
    }

    /**
     * Verifies that a single call to {@code setFrom} stores the exact string
     * (including empty, whitespace‑only and Unicode values) and that
     * {@code getFrom()} returns the same reference.
     */
    @ParameterizedTest(name = "[{index}] setFrom(''{0}'') → getFrom() = ''{1}''")
    @MethodSource("singleCallProvider")
    void setFromSingleCall_ShouldStoreExactValue(String input, String expected) {
        // WHEN
        appender.setFrom(input);
        // THEN
        assertEquals(expected, appender.getFrom(), "The value passed to setFrom should be returned unchanged by getFrom");
    }

    /**
     * Tests that a series of {@code setFrom} calls results in the last supplied
     * value being stored, regardless of the values that preceded it.
     *
     * @param values   the sequence of strings to pass to {@code setFrom}
     * @param expected the value that should be returned by {@code getFrom}
     *                 after the final call
     */
    @ParameterizedTest(name = "[{index}] setFrom sequence {0} → final getFrom() = ''{1}''")
    @MethodSource("multipleCallsProvider")
    void setFromMultipleCalls_ShouldOverwritePreviousValues(List<String> values, String expected) {
        // Apply each value in order
        for (String v : values) {
            appender.setFrom(v);
        }
        // Verify that the stored value matches the expectation
        assertEquals(expected, appender.getFrom(), () -> "After calls " + values + " the final stored value should be '" + expected + "'");
    }
}