package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSubject_Test {

    private TestSMTPAppender appender;

    /**
     * Simple concrete implementation used for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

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

        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<Object> cb, Object lastEventObject) {
            // No‑op for this test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a fresh appender before each test
        appender = new TestSMTPAppender();
        // Minimal configuration – many setters are optional for setSubject()
        appender.setLayout(mock(Layout.class));
        // A dummy session to avoid NPEs if the appender internally accesses it
        appender.session = Session.getDefaultInstance(System.getProperties());
        // Use a default discriminator to avoid null checks inside the base class
        appender.setDiscriminator(new DefaultDiscriminator<>());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources
        appender.stop();
    }

    /**
     * Supplies the test data for {@link #setSubjectStoresExactValue(String, String)}.
     *
     * @return a stream of arguments: <subject to set>, <expected result from getSubject()>
     */
    private static Stream<Arguments> subjectProvider() {
        return Stream.of(// normal non‑empty string
        Arguments.of("Test email subject", "Test email subject"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null), // whitespace only
        Arguments.of("   ", "   "), // string with embedded new‑line characters
        Arguments.of("Line1\nLine2\nLine3", "Line1\nLine2\nLine3"), // a variety of punctuation and symbols
        Arguments.of("Special chars !@#$%^&*()_+-=[]{}|;:'\",.<>/?`~", "Special chars !@#$%^&*()_+-=[]{}|;:'\",.<>/?`~"), // Unicode characters (emoji, non‑Latin scripts)
        Arguments.of("😀🚀✨漢字", "😀🚀✨漢字"), // Logback pattern placeholders – should be stored verbatim
        Arguments.of("%d{HH:mm:ss} %-5level %logger - %msg", "%d{HH:mm:ss} %-5level %logger - %msg"));
    }

    @Test
    void setSubjectShouldStoreProvidedValue() {
        // given
        String expected = "Test Subject";
        // when
        appender.setSubject(expected);
        // then
        assertEquals(expected, appender.getSubject(), "The subject retrieved via getSubject() should match the value passed to setSubject()");
    }

    @Test
    void setSubjectShouldAllowNullValue() {
        // given
        String expected = null;
        // when
        appender.setSubject(expected);
        // then
        assertNull(appender.getSubject(), "getSubject() should return null when setSubject(null) is invoked");
    }

    @Test
    void setSubjectMultipleTimesShouldOverridePreviousValue() {
        // given
        String first = "First Subject";
        String second = "Second Subject";
        // when
        appender.setSubject(first);
        appender.setSubject(second);
        // then
        assertEquals(second, appender.getSubject(), "Subsequent calls to setSubject should replace the earlier value");
    }

    /**
     * Verifies that {@code setSubject} stores the exact value that is passed,
     * including empty strings, whitespace, new‑lines, special characters,
     * Unicode symbols and Logback pattern placeholders.
     *
     * @param input    the value supplied to {@code setSubject}
     * @param expected the value that {@code getSubject()} should return
     */
    @ParameterizedTest(name = "[{index}] setSubject({0}) → getSubject() = {1}")
    @MethodSource("subjectProvider")
    void setSubjectStoresExactValue(String input, String expected) {
        // when
        appender.setSubject(input);
        // then
        assertEquals(expected, appender.getSubject(), "getSubject() should return the exact value passed to setSubject()");
    }

    @Test
    void setSubjectRepeatedEmptyStringShouldRemainEmpty() {
        // when
        appender.setSubject("");
        appender.setSubject("");
        appender.setSubject("");
        // then
        assertEquals("", appender.getSubject(), "Repeated empty strings should leave the subject as an empty string");
    }

    @Test
    void setSubjectVeryLongStringShouldBeStoredWithoutTruncation() {
        // given a string of 10,000 'a' characters
        String longSubject = "a".repeat(10_000);
        // when
        appender.setSubject(longSubject);
        // then
        assertNotNull(appender.getSubject(), "Subject should not be null after setting a long value");
        assertEquals(10_000, appender.getSubject().length(), "The stored subject should have the same length as the input string");
        assertTrue(appender.getSubject().chars().allMatch(ch -> ch == 'a'), "All characters in the stored subject should be 'a'");
    }
}
