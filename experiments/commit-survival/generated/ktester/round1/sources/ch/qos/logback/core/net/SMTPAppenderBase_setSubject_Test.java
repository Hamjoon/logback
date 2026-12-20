package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.OptionHelper;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSubject_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete implementation of the abstract class for testing purposes.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for test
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
            // no‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the instance after each test.
        // ensure any internal resources are released.
        appender.stop();
        appender = null;
    }

    /**
     * Provides a stream of arguments: the subject to set and the expected value
     * returned by {@code getSubject()}.
     */
    private static Stream<Arguments> subjectProvider() {
        return Stream.of(// empty string
        Arguments.of("", ""), // whitespace only
        Arguments.of("   ", "   "), // newline character preserved
        Arguments.of("Line1\nLine2", "Line1\nLine2"), // Unicode (Chinese) characters
        Arguments.of("测试主题", "测试主题"), // long string (10 000 'a's)
        Arguments.of("a".repeat(10_000), "a".repeat(10_000)), // format‑like placeholders stored literally
        Arguments.of("%d %p %c", "%d %p %c"), // leading and trailing spaces preserved
        Arguments.of("  Leading and trailing spaces  ", "  Leading and trailing spaces  "), // tab characters preserved
        Arguments.of("\tTab\tSeparated\t", "\tTab\tSeparated\t"), // emoji / supplementary Unicode
        Arguments.of("Subject with emoji 🚀", "Subject with emoji 🚀"));
    }

    @Test
    void setSubject_shouldStoreProvidedString() {
        // given
        String expectedSubject = "Test Subject";
        // when
        appender.setSubject(expectedSubject);
        // then
        assertEquals(expectedSubject, appender.getSubject(), "The subject retrieved via getSubject() should match the value set by setSubject()");
    }

    @Test
    void setSubject_withNull_shouldStoreNull() {
        // given
        String expectedSubject = null;
        // when
        appender.setSubject(expectedSubject);
        // then
        assertNull(appender.getSubject(), "getSubject() should return null when setSubject(null) is called");
    }

    @ParameterizedTest(name = "setSubject(''{0}'') should store exact value")
    @MethodSource("subjectProvider")
    void setSubject_variousInputs_shouldStoreExactValue(String input, String expected) {
        // when
        appender.setSubject(input);
        // then
        assertEquals(expected, appender.getSubject(), () -> "Expected subject to be stored exactly as provided. Input: [" + input + "]");
    }

    @Test
    void setSubject_multipleCalls_lastCallWins() {
        // first call
        appender.setSubject("First Subject");
        assertEquals("First Subject", appender.getSubject(), "First call should store its value");
        // second call overwrites the first one
        appender.setSubject("Second Subject");
        assertEquals("Second Subject", appender.getSubject(), "Second call should overwrite the previous subject");
    }
}