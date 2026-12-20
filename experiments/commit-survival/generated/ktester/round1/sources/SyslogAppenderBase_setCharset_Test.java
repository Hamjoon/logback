package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Layout;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setCharset_Test {

    private TestSyslogAppender appender;

    /**
     * Concrete implementation used only for testing the base class behaviour.
     * It supplies a dummy {@link SyslogOutputStream} (a Mockito mock) so that
     * {@link SyslogAppenderBase#start()} does not fail.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        /**
         * A mock that pretends to be a functional SyslogOutputStream.
         */
        private final SyslogOutputStream dummySos = mock(SyslogOutputStream.class);

        {
            // The start() method reads the send‑buffer size; provide a safe value.
            // Use doReturn to avoid invoking the method (which throws SocketException).
//             doReturn(0).when(dummySos).getSendBufferSize();
        }

        @Override
        public Layout<Object> buildLayout() {
            // Not needed for the charset test.
            return null;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            // Return the mock instead of a real network stream.
            return dummySos;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Not needed for the charset test.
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
        // Ensure the appender is stopped after each test (good practice for AppenderBase).
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Arguments> multipleCallsProvider() {
        return Stream.of(Arguments.of(StandardCharsets.ISO_8859_1, StandardCharsets.UTF_16, StandardCharsets.UTF_16), Arguments.of(StandardCharsets.UTF_8, null, null));
    }

    private static Stream<Arguments> variousCharsetsProvider() {
        return Stream.of(Arguments.of(StandardCharsets.US_ASCII), Arguments.of(StandardCharsets.UTF_16BE), Arguments.of(Charset.forName("windows-1252")));
    }

    @Test
    void setCharset_assignsProvidedCharset() {
        // GIVEN
        Charset expected = StandardCharsets.UTF_8;
        // WHEN
        appender.setCharset(expected);
        // THEN
        assertEquals(expected, appender.getCharset(), "The charset set via setCharset should be returned by getCharset");
    }

    @Test
    void setCharset_allowsNullValue() {
        // GIVEN
        Charset expected = null;
        // WHEN
        appender.setCharset(expected);
        // THEN
        assertNull(appender.getCharset(), "getCharset should return null when setCharset is called with null");
    }

    @ParameterizedTest(name = "{index}: first={0}, second={1}, expected={2}")
    @MethodSource("multipleCallsProvider")
    void setCharset_multipleCalls(Charset first, Charset second, Charset expected) {
        // GIVEN first charset
        appender.setCharset(first);
        // WHEN second charset overwrites the first
        appender.setCharset(second);
        // THEN the getter reflects the most recent value (including null)
        assertEquals(expected, appender.getCharset(), "After two calls, getCharset should return the charset from the second call");
    }

    @Test
    void setCharset_afterStart_updatesValue() {
        // GIVEN a charset before the appender is started
        appender.setCharset(StandardCharsets.US_ASCII);
        // The start() method may need a host; set a dummy value to avoid
        // potential UnknownHostException in the real implementation.
        appender.setSyslogHost("localhost");
        // start the appender (may initialise internal resources)
        appender.start();
        // WHEN a new charset is set after start
        appender.setCharset(StandardCharsets.UTF_8);
        // THEN the getter reflects the new value
        assertEquals(StandardCharsets.UTF_8, appender.getCharset(), "Charset should be updatable after start()");
    }

    @Test
    void setCharset_afterStop_updatesValue() {
        // GIVEN a charset before stopping the appender
        appender.setCharset(StandardCharsets.UTF_16);
        // Ensure start() succeeds before we stop, to bring the appender into a started state.
        appender.setSyslogHost("localhost");
        appender.start();
        // bring the appender to stopped state
        appender.stop();
        // WHEN a new charset is set after stop
        appender.setCharset(StandardCharsets.ISO_8859_1);
        // THEN the getter reflects the new value
        assertEquals(StandardCharsets.ISO_8859_1, appender.getCharset(), "Charset should be updatable after stop()");
    }

    @ParameterizedTest(name = "{index}: charset={0}")
    @MethodSource("variousCharsetsProvider")
    void setCharset_variousCharsets(Charset charset) {
        // GIVEN a specific charset instance
        appender.setCharset(charset);
        // THEN getCharset returns exactly the same instance
        assertEquals(charset, appender.getCharset(), "getCharset should return the charset that was set");
    }
}