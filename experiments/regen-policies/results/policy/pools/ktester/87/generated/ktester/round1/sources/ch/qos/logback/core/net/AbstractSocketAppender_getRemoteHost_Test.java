package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_getRemoteHost_Test {

    private TestAppender appender;

    /**
     * Concrete test implementation of the abstract class.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Not needed for these tests
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No‑op for testing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release reference – helps GC and ensures isolation
        appender = null;
    }

    private static Stream<Arguments> provideHostStrings() {
        String whitespace = "   ";
        String leadingTrailing = "  host.example.com  ";
        String specialChars = "my_host-123.example.com!$&'()*+,;=";
        String unicode = "服务器.example.com";
        // a long string (e.g., 1024 'a' characters)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1024; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        return Stream.of(Arguments.of(whitespace, whitespace), Arguments.of(leadingTrailing, leadingTrailing), Arguments.of(specialChars, specialChars), Arguments.of(unicode, unicode), Arguments.of(longString, longString));
    }

    @Test
    void getRemoteHostReturnsNullWhenNotSet() {
        // given – no remote host has been configured
        // when
        String remoteHost = appender.getRemoteHost();
        // then
        assertNull(remoteHost, "Remote host should be null before it is set");
    }

    @Test
    void getRemoteHostReturnsValuePreviouslySet() {
        // given
        String expectedHost = "example.com";
        appender.setRemoteHost(expectedHost);
        // when
        String actualHost = appender.getRemoteHost();
        // then
        assertEquals(expectedHost, actualHost, "getRemoteHost() should return the value previously supplied to setRemoteHost()");
    }

    @Test
    void getRemoteHostReturnsEmptyStringWhenSetToEmpty() {
        // given
        appender.setRemoteHost("");
        // when
        String actual = appender.getRemoteHost();
        // then
        assertEquals("", actual, "Empty string should be stored unchanged");
    }

    @Test
    void getRemoteHostReturnsNullWhenExplicitlySetToNull() {
        // given
        appender.setRemoteHost(null);
        // when
        String actual = appender.getRemoteHost();
        // then
        assertNull(actual, "Explicit null should reset the remote host to null");
    }

    @Test
    void getRemoteHostReflectsMostRecentUpdate() {
        // given – set two different hosts sequentially
        appender.setRemoteHost("first.example.com");
        appender.setRemoteHost("second.example.org");
        // when
        String actual = appender.getRemoteHost();
        // then
        assertEquals("second.example.org", actual, "The most recent call to setRemoteHost should be reflected");
    }

    @ParameterizedTest(name = "[{index}] setRemoteHost(\"{0}\") => getRemoteHost() == \"{1}\"")
    @MethodSource("provideHostStrings")
    void getRemoteHostHandlesVariousStrings(String input, String expected) {
        // given
        appender.setRemoteHost(input);
        // when
        String actual = appender.getRemoteHost();
        // then
        assertEquals(expected, actual, () -> "Expected getRemoteHost() to return the exact string that was set");
    }
}