package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setSuffixPattern_Test {

    private TestSyslogAppender appender;

    /**
     * Concrete subclass used only for testing the non‑abstract behaviour.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public Layout<Object> buildLayout() {
            // not needed for this test
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // not needed for this test
            return null;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // not needed for this test
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSyslogAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test (good practice for AppenderBase subclasses).
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Provides a variety of suffix patterns, including null, empty string,
     * whitespace‑preserving, and Unicode characters.
     */
    private static Stream<Arguments> provideSuffixPatterns() {
        return Stream.of(Arguments.of("%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n"), Arguments.of("mySuffix"), // empty string
        Arguments.of(""), // null value
        Arguments.of((String) null), Arguments.of("   leading and trailing spaces   "), // Unicode & special chars
        Arguments.of("特殊字符!@#€"));
    }

    @Test
    void shouldStoreProvidedSuffixPattern() {
        // GIVEN
        String expectedPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        // WHEN
        appender.setSuffixPattern(expectedPattern);
        // THEN
        assertEquals(expectedPattern, appender.getSuffixPattern(), "The suffixPattern set via setSuffixPattern should be returned by getSuffixPattern");
    }

    @ParameterizedTest(name = "setSuffixPattern with value: \"{0}\"")
    @MethodSource("provideSuffixPatterns")
    void setSuffixPattern_ShouldStoreValueAndLeaveOtherPropertiesUntouched(String suffixPattern) {
        // Capture the original state of other properties.
        String originalFacility = appender.getFacility();
        String originalSyslogHost = appender.getSyslogHost();
        int originalPort = appender.getPort();
        int originalMaxMessageSize = appender.getMaxMessageSize();
        java.nio.charset.Charset originalCharset = appender.getCharset();
        Layout<Object> originalLayout = appender.getLayout();
        // WHEN: set the suffix pattern
        appender.setSuffixPattern(suffixPattern);
        // THEN: the getter must return exactly what we set (including null)
        assertEquals(suffixPattern, appender.getSuffixPattern(), "getSuffixPattern() should return the value passed to setSuffixPattern()");
        // AND: no other property should have been altered by this simple setter
        assertEquals(originalFacility, appender.getFacility(), "Facility should remain unchanged");
        assertEquals(originalSyslogHost, appender.getSyslogHost(), "Syslog host should remain unchanged");
        assertEquals(originalPort, appender.getPort(), "Port should remain unchanged");
        assertEquals(originalMaxMessageSize, appender.getMaxMessageSize(), "Max message size should remain unchanged");
        assertEquals(originalCharset, appender.getCharset(), "Charset should remain unchanged");
        assertEquals(originalLayout, appender.getLayout(), "Layout should remain unchanged");
    }

    @Test
    void setSuffixPatternAdditional_ShouldHandleVeryLongPattern() {
        // GIVEN: a pattern consisting of 10,000 'a' characters.
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String veryLongPattern = sb.toString();
        // WHEN: we set this huge pattern
        appender.setSuffixPattern(veryLongPattern);
        // THEN: the stored pattern must be identical and its length must be 10,000
        assertNotNull(appender.getSuffixPattern(), "The suffix pattern should not be null after setting a long value");
        assertEquals(10_000, appender.getSuffixPattern().length(), "The stored suffix pattern should have the same length as the input");
        assertEquals(veryLongPattern, appender.getSuffixPattern(), "The stored suffix pattern should be exactly the input string");
    }
}