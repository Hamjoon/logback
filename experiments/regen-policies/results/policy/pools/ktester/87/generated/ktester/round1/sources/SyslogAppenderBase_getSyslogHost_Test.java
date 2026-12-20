package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getSyslogHost_Test {

    @Mock
    Layout<Object> // mocked layout – not used directly
    mockLayout;

    @Mock
    SyslogOutputStream // mocked output stream – not used directly
    mockOutputStream;

    private TestSyslogAppender appender;

    /**
     * Concrete implementation used for testing.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        private final Layout<Object> layout;

        private final SyslogOutputStream outputStream;

        TestSyslogAppender(Layout<Object> layout, SyslogOutputStream outputStream) {
            this.layout = layout;
            this.outputStream = outputStream;
        }

        @Override
        public Layout<Object> buildLayout() {
            return layout;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            return outputStream;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Not relevant for the current tests
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid state leakage.
        appender = new TestSyslogAppender(mockLayout, mockOutputStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender if it was started; safe even if never started.
        appender.stop();
    }

    /**
     * Supplies a set of (input, expected) pairs for the {@code setSyslogHost / getSyslogHost}
     * round‑trip tests.  The data originates from the JSON test case description.
     */
    private static Stream<Arguments> syslogHostProvider() {
        return Stream.of(// input value, expected value after getter call, description
        Arguments.of("192.168.1.100", "192.168.1.100", "After calling setSyslogHost(\"192.168.1.100\"), the getter must return the exact string."), Arguments.of("", "", "Explicitly setting an empty string should be returned unchanged (not converted to null)."), Arguments.of(null, null, "Setting null via setSyslogHost(null) should be reflected as null."));
    }

    @Test
    void getSyslogHost_returnsNullWhenNotSet() {
        // GIVEN – a freshly created appender (no host configured)
        // WHEN
        String host = appender.getSyslogHost();
        // THEN
        assertNull(host, "Expected syslogHost to be null when not configured");
    }

    @Test
    void getSyslogHost_returnsValueProvidedViaSetter() {
        // GIVEN
        String expectedHost = "log.example.com";
        appender.setSyslogHost(expectedHost);
        // WHEN
        String actualHost = appender.getSyslogHost();
        // THEN
        assertEquals(expectedHost, actualHost, "getSyslogHost should return the value set by setSyslogHost");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("syslogHostProvider")
    void setAndGetSyslogHost_variousValues(String input, String expected, String description) {
        // GIVEN – a fresh appender and a specific syslog host value
        appender.setSyslogHost(input);
        // WHEN
        String actual = appender.getSyslogHost();
        // THEN
        assertEquals(expected, actual, () -> "Getter returned unexpected value. Scenario: " + description);
    }
}
