package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getMaxMessageSize_Test {

    @Mock
    Layout<String> layoutMock;

    @Mock
    SyslogOutputStream sosMock;

    private TestSyslogAppender appender;

    /**
     * Concrete subclass used only for testing the non‑abstract behaviour.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        private final Layout<String> layout;

        private final SyslogOutputStream sos;

        TestSyslogAppender(Layout<String> layout, SyslogOutputStream sos) {
            this.layout = layout;
            this.sos = sos;
        }

        @Override
        public Layout<String> buildLayout() {
            return layout;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws java.net.UnknownHostException, java.net.SocketException {
            return sos;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // The severity is irrelevant for the getMaxMessageSize test.
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        appender = new TestSyslogAppender(layoutMock, sosMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent.
        appender = null;
    }

    @Test
    void defaultMaxMessageSizeIsZero() {
        // GIVEN – a freshly constructed appender (setup in @BeforeEach)
        // WHEN
        int size = appender.getMaxMessageSize();
        // THEN
        assertEquals(0, size, "The default maxMessageSize should be 0 before any explicit configuration.");
    }

    @Test
    void setMaxMessageSizeReturnsConfiguredValue() {
        // GIVEN
        int expected = 42_000;
        appender.setMaxMessageSize(expected);
        // WHEN
        int actual = appender.getMaxMessageSize();
        // THEN
        assertEquals(expected, actual, "getMaxMessageSize should return the value previously set via setMaxMessageSize.");
    }
}
