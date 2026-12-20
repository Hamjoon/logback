package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_setRemoteHost_Test {

    /**
     * Instance AbstractSocketAppender_setRemoteHost_Testa concrete subclass used for the tests.
     */
    private TestStringSocketAppender appender;

    /**
     * Minimal concrete implementation AbstractSocketAppender_setRemoteHost_Test{@link AbstractSocketAppender}
     * for the purpose AbstractSocketAppender_setRemoteHost_Testunit testing {@code setRemoteHost}.
     *
     * @param <E> the type AbstractSocketAppender_setRemoteHost_Testthe logging event (String is sufficient for the test)
     */
    private static class TestStringSocketAppender extends AbstractSocketAppender<String> {

        TestStringSocketAppender() {
            // invokes the protected no‑arg constructor
            super();
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Simple identity transformer – not used in these tests.
            return event -> event;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing needed for the test.
        }
        // The remaining abstract members are inherited from AppenderBase and
        // SocketConnector.ExceptionHandler; they have default (empty) implementations
        // that are sufficient for this unit test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the protected no‑arg constructor (it creates default QueueFactory
        // and ObjectWriterFactory instances). The subclass does not need any
        // additional configuration.
        appender = new TestStringSocketAppender();
        // The appender must be started before it can be used according to AppenderBase contract.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Arguments> setRemoteHostArguments() {
        return Stream.of(// normal non‑null host
        Arguments.of("logback.example.com", "logback.example.com", "Set a normal non‑null host name and verify that getRemoteHost() returns the same value."), // null host (already covered by an explicit test, but kept for completeness)
        Arguments.of(null, null, "Set the remote host to null and verify that getRemoteHost() returns null."), // empty string
        Arguments.of("", "", "Set the remote host to an empty string and verify that getRemoteHost() returns an empty string."), // whitespace only
        Arguments.of("   ", "   ", "Set the remote host to a string containing only whitespace and verify that the value is stored unchanged."), // very long host name
        Arguments.of("aVeryLongHostNameThatExceedsTypicalLengthsForTestingPurposes.example.org", "aVeryLongHostNameThatExceedsTypicalLengthsForTestingPurposes.example.org", "Set a very long host name to ensure the setter does not truncate or alter the input."));
    }

    private static Stream<Arguments> setRemoteHostAdditionalArguments() {
        return Stream.of(Arguments.of("a", "a", "Set the remote host to a single‑character string and verify that getRemoteHost() returns the exact same value.", "single character"), Arguments.of("!@#$%^&*()", "!@#$%^&*()", "Set the remote host to a string containing only special punctuation characters and verify that the value is stored unchanged.", "special punctuation"), Arguments.of("例子.测试", "例子.测试", "Set the remote host to a Unicode string (non‑ASCII characters) and verify that getRemoteHost() returns the same Unicode value.", "unicode characters"), Arguments.of("192.168.1.1", "192.168.1.1", "Set the remote host to an IPv4 address expressed as a string and verify that it is stored verbatim.", "IPv4 address"), Arguments.of("[2001:db8::1]", "[2001:db8::1]", "Set the remote host to an IPv6 address (including brackets) and verify that the setter does not modify the string.", "IPv6 address"), Arguments.of(" host.com ", " host.com ", "Set the remote host to a string with leading and trailing whitespace and verify that the whitespace is preserved.", "leading/trailing whitespace"), Arguments.of("host\n.com", "host\n.com", "Set the remote host to a string containing a newline character and verify that the exact string is stored.", "newline character"), Arguments.of("host\t.com", "host\t.com", "Set the remote host to a string containing a tab character and verify that the value remains unchanged.", "tab character"));
    }

    @Test
    void setRemoteHost_assignsValue_correctly() {
        // given
        String expectedHost = "logback.example.com";
        // when
        appender.setRemoteHost(expectedHost);
        // then
        assertEquals(expectedHost, appender.getRemoteHost(), "The remote host set via setRemoteHost should be returned by getRemoteHost");
    }

    @Test
    void setRemoteHost_allowsNullValue() {
        // given
        String expectedHost = null;
        // when
        appender.setRemoteHost(expectedHost);
        // then
        assertNull(appender.getRemoteHost(), "getRemoteHost should return null when setRemoteHost is called with null");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("setRemoteHostArguments")
    void setRemoteHost_variousInputs(String host, String expected, String description) {
        // when
        appender.setRemoteHost(host);
        // then
        assertEquals(expected, appender.getRemoteHost(), () -> "Failed case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("setRemoteHostAdditionalArguments")
    void setRemoteHost_additionalScenarios(String host, String expected, String description, String displayName) {
        // when
        appender.setRemoteHost(host);
        // then
        assertEquals(expected, appender.getRemoteHost(), () -> "Failed case: " + description);
    }

    @Test
    void setRemoteHost_multipleCalls_lastValueWins() {
        // given
        String first = "first.example.com";
        String second = "second.example.com";
        // when
        appender.setRemoteHost(first);
        appender.setRemoteHost(second);
        // then
        assertEquals(second, appender.getRemoteHost(), "The second call to setRemoteHost should overwrite the first value.");
    }
}
