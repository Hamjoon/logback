package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.nio.charset.Charset;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_start_Test {

    @Mock
    Layout<Object> mockLayout;

    @Mock
    SyslogOutputStream mockSos;

    static class TestSyslogAppender extends SyslogAppenderBase<Object> {

        private final Layout<Object> layout;

        private final SyslogOutputStream sos;

        TestSyslogAppender(Layout<Object> layout, SyslogOutputStream sos) {
            this.layout = layout;
            this.sos = sos;
        }

        @Override
        public Layout<Object> buildLayout() {
            return layout;
        }

        @Override
        public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
            return sos;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        reset(mockLayout, mockSos);
    }

    private static Stream<Arguments> facilityValidationProvider() {
        return Stream.of(Arguments.of(null, true), Arguments.of("LOCAL0", false));
    }

    @Test
    void testStartWithValidConfiguration() throws Exception {
        when(mockSos.getSendBufferSize()).thenReturn(2048);
        TestSyslogAppender appender = spy(new TestSyslogAppender(mockLayout, mockSos));
        appender.setFacility("USER");
        appender.setCharset(null);
        appender.setMaxMessageSize(0);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        assertNotNull(appender.getCharset(), "Charset should be defaulted");
        assertEquals(2048, appender.getMaxMessageSize(), "maxMessageSize should be set to the system datagram size");
        assertNotNull(appender.getLayout(), "Layout must be non‑null after start");
        verify(appender, never()).addError(anyString(), any(Throwable.class));
    }

    @Test
    void testStartMissingFacility() throws Exception {
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        TestSyslogAppender appender = spy(new TestSyslogAppender(mockLayout, mockSos));
        appender.setCharset(Charset.forName("UTF-8"));
        appender.setMaxMessageSize(0);
        appender.start();
        assertFalse(appender.isStarted(), "Appender must NOT be started when facility is missing");
        verify(appender).addError("The Facility option is mandatory");
    }

    @Test
    void testStartMaxMessageSizeExceedsDatagramSize() throws Exception {
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        TestSyslogAppender appender = spy(new TestSyslogAppender(mockLayout, mockSos));
        appender.setFacility("LOCAL0");
        appender.setMaxMessageSize(5000);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should still start despite oversized maxMessageSize");
        verify(appender).addWarn(contains("maxMessageSize of [5000] is larger than the system defined datagram size"));
        assertEquals(5000, appender.getMaxMessageSize(), "maxMessageSize must remain the user‑specified value when it exceeds the system size");
    }

    @Test
    void testStartHandlesUnknownHostException() throws Exception {
        TestSyslogAppender appender = spy(new TestSyslogAppender(mockLayout, mockSos) {

            @Override
            public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
                throw new UnknownHostException("host not found");
            }
        });
        appender.setFacility("USER");
        appender.setMaxMessageSize(0);
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not start when UnknownHostException occurs");
        verify(appender).addError(eq("Could not create SyslogWriter"), any(UnknownHostException.class));
    }

    @Test
    void testStartHandlesSocketExceptionGracefully() throws Exception {
        TestSyslogAppender appender = spy(new TestSyslogAppender(mockLayout, mockSos) {

            @Override
            public SyslogOutputStream createOutputStream() throws UnknownHostException, SocketException {
                throw new SocketException("bind error");
            }
        });
        appender.setFacility("USER");
        appender.setMaxMessageSize(0);
        appender.start();
        assertTrue(appender.isStarted(), "Appender should start even if a SocketException is thrown");
        // Adjusted verification to match the two‑argument overload used by SyslogAppenderBase
        verify(appender).addWarn(contains("Failed to bind to a random datagram socket"), any(SocketException.class));
    }

    @ParameterizedTest(name = "{index}: facility={0}")
    @MethodSource("facilityValidationProvider")
    void testFacilityValidation(String facility, boolean expectError) throws Exception {
        when(mockSos.getSendBufferSize()).thenReturn(1024);
        TestSyslogAppender appender = spy(new TestSyslogAppender(mockLayout, mockSos));
        if (facility != null) {
            appender.setFacility(facility);
        }
        appender.setCharset(Charset.forName("UTF-8"));
        appender.setMaxMessageSize(0);
        appender.start();
        if (expectError) {
            assertFalse(appender.isStarted(), "Appender must NOT start when facility is missing");
            verify(appender).addError("The Facility option is mandatory");
        } else {
            assertTrue(appender.isStarted(), "Appender should start when facility is provided");
            verify(appender, never()).addError(eq("The Facility option is mandatory"));
        }
    }

    @Test
    void testStartMissingFacilityAndUnknownHostException() throws Exception {
        TestSyslogAppender appender = spy(new TestSyslogAppender(null, mockSos) {

            @Override
            public SyslogOutputStream createOutputStream() throws UnknownHostException {
                throw new UnknownHostException("host not found");
            }
        });
        appender.setCharset(Charset.forName("UTF-8"));
        appender.setMaxMessageSize(0);
        appender.start();
        assertFalse(appender.isStarted(), "Appender must not start when both facility is missing and UnknownHostException occurs");
        verify(appender).addError("The Facility option is mandatory");
        verify(appender).addError(eq("Could not create SyslogWriter"), any(UnknownHostException.class));
    }
}
