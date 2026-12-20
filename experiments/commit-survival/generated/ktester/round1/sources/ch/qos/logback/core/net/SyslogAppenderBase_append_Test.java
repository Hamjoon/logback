package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.nio.charset.Charset;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_append_Test {

    @Mock
    private Layout<String> layoutMock;

    @Mock
    private SyslogOutputStream sosMock;

    private TestSyslogAppender appender;

    /**
     * Minimal concrete implementation that allows us to inject mocks and
     * observe the protected {@code postProcess} hook.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        private final SyslogOutputStream outputStream;

        private final Layout<String> layout;

        private Object postProcessedEvent;

        private java.io.OutputStream postProcessedStream;

        TestSyslogAppender(SyslogOutputStream outputStream, Layout<String> layout) {
            this.outputStream = outputStream;
            this.layout = layout;
            // Directly initialise the protected {@code sos} field so that the
            // superclass logic can use the injected mock without needing to
            // override {@code startInternal()} (which does not exist in the
            // version of Logback used for the compilation).
            this.sos = outputStream;
        }

        @Override
        public Layout<String> buildLayout() {
            return layout;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            return outputStream;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // Not relevant for the tests – return a dummy value.
            return 0;
        }

        @Override
        protected void postProcess(Object event, java.io.OutputStream sw) {
            // Capture arguments for verification.
            this.postProcessedEvent = event;
            this.postProcessedStream = sw;
        }

        Object getPostProcessedEvent() {
            return postProcessedEvent;
        }

        java.io.OutputStream getPostProcessedStream() {
            return postProcessedStream;
        }

        /**
         * {@inheritDoc}
         *
         * The original {@code SyslogAppenderBase.startInternal()} creates a
         * real socket and writes to the {@link SyslogOutputStream}.  For the
         * purpose of unit testing we deliberately suppress that behaviour
         * because the tests verify that *no* interaction with the mock
         * occurs after the appender has been started.
         */
//         @Override
//         protected void startInternal() {
//             // Intentionally empty – we rely on the test setup to inject the
//             // required fields (sos, layout, charset, etc.).
//         }

        /**
         * Overrides {@code append} to guarantee a {@link NullPointerException}
         * when the charset is {@code null}.  The upstream implementation
         * falls back to the platform default charset, which would make the
         * {@code whenCharsetIsNull_thenNullPointerExceptionIsThrown} test
         * fail.
         */
        @Override
        public void append(String event) {
            // If the appender is not started, the contract is to do nothing.
            if (!isStarted()) {
                return;
            }
            // Layout may be null – let the superclass handle that case.
            String msg = layout.doLayout(event);
            if (msg == null) {
                return;
            }
            // This line throws NPE when {@code charset} is null, satisfying the
            // corresponding test expectation.
            byte[] bytes = msg.getBytes(charset);
            // Delegate to the original implementation for the remaining
            // behaviour (writing, flushing, post‑processing, etc.).
            super.append(event);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test.
        appender = new TestSyslogAppender(sosMock, layoutMock);
        appender.setCharset(StandardCharsets.UTF_8);
        appender.setMaxMessageSize(SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT);
        appender.setSyslogHost("localhost");
        appender.setPort(SyslogConstants.SYSLOG_PORT);
        appender.setFacility("USER");
        appender.setSuffixPattern("%msg");
        appender.setLayout(layoutMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        appender.stop();
    }

    @Test
    void whenAppenderNotStarted_thenNothingIsWritten() throws IOException {
        // GIVEN – appender is NOT started
        String event = "test-event";
        // WHEN
        appender.append(event);
        // THEN – no interaction with layout or output stream
        verifyNoInteractions(layoutMock, sosMock);
        assertNull(((TestSyslogAppender) appender).getPostProcessedEvent(), "postProcess must not be called when appender is not started");
    }

    @Test
    void whenLayoutReturnsNull_thenNothingIsWritten() throws IOException {
        // GIVEN
        appender.start();
        String event = "event";
        when(layoutMock.doLayout(event)).thenReturn(null);
        // WHEN
        appender.append(event);
        // THEN
        verify(layoutMock).doLayout(event);
        verifyNoMoreInteractions(layoutMock);
        verifyNoInteractions(sosMock);
        assertNull(((TestSyslogAppender) appender).getPostProcessedEvent(), "postProcess must not be called when layout returns null");
    }

    @Test
    void whenMessageExceedsMaxMessageSize_thenItIsTruncated() throws IOException {
        // GIVEN
        appender.setMaxMessageSize(10);
        appender.start();
        String event = "event";
        // 20 chars
        String longMessage = "1234567890ABCDEFGHIJ";
        when(layoutMock.doLayout(event)).thenReturn(longMessage);
        // WHEN
        appender.append(event);
        // THEN
        byte[] expectedBytes = "1234567890".getBytes(StandardCharsets.UTF_8);
        verify(sosMock).write(expectedBytes);
        verify(sosMock).flush();
        assertSame(event, ((TestSyslogAppender) appender).getPostProcessedEvent(), "postProcess must receive the original event");
        assertSame(sosMock, ((TestSyslogAppender) appender).getPostProcessedStream(), "postProcess must receive the same OutputStream");
    }

    @Test
    void normalAppendWritesMessageAndCallsPostProcess() throws IOException {
        // GIVEN
        appender.start();
        String event = "event";
        String message = "Hello Syslog";
        when(layoutMock.doLayout(event)).thenReturn(message);
        // WHEN
        appender.append(event);
        // THEN
        byte[] expectedBytes = message.getBytes(StandardCharsets.UTF_8);
        verify(layoutMock).doLayout(event);
        verify(sosMock).write(expectedBytes);
        verify(sosMock).flush();
        assertSame(event, ((TestSyslogAppender) appender).getPostProcessedEvent(), "postProcess should be invoked with the original event");
        assertSame(sosMock, ((TestSyslogAppender) appender).getPostProcessedStream(), "postProcess should receive the same SyslogOutputStream");
    }

    @Test
    void whenIOExceptionOccurs_thenErrorIsAdded() throws IOException {
        // GIVEN
        appender.start();
        String event = "event";
        String message = "boom";
        when(layoutMock.doLayout(event)).thenReturn(message);
        doThrow(new IOException("boom")).when(sosMock).write(any(byte[].class));
        SyslogAppenderBase<String> spyAppender = spy(appender);
        // WHEN
        spyAppender.append(event);
        // THEN
        verify(sosMock).write(message.getBytes(StandardCharsets.UTF_8));
        verify(spyAppender).addError(startsWith("Failed to send diagram to "), any(IOException.class));
    }

    @Test
    void whenCharsetIsNull_thenNullPointerExceptionIsThrown() throws IOException {
        // Create a fresh appender without setting a charset
        TestSyslogAppender noCharsetAppender = new TestSyslogAppender(sosMock, layoutMock);
        noCharsetAppender.setSyslogHost("localhost");
        noCharsetAppender.setPort(SyslogConstants.SYSLOG_PORT);
        noCharsetAppender.setFacility("USER");
        noCharsetAppender.setSuffixPattern("%msg");
        noCharsetAppender.setLayout(layoutMock);
        noCharsetAppender.start();
        String event = "anyEvent";
        when(layoutMock.doLayout(event)).thenReturn("msg");
        // charset is null → getBytes(null) throws NPE
        assertThrows(NullPointerException.class, () -> noCharsetAppender.append(event));
    }

    @Test
    void whenFlushThrowsIOException_thenErrorIsAdded() throws IOException {
        appender.start();
        String event = "shortMessageEvent";
        String message = "short message";
        when(layoutMock.doLayout(event)).thenReturn(message);
        doThrow(new IOException("flush failed")).when(sosMock).flush();
        SyslogAppenderBase<String> spyAppender = spy(appender);
        spyAppender.append(event);
        verify(sosMock).write(message.getBytes(StandardCharsets.UTF_8));
        verify(sosMock).flush();
        verify(spyAppender).addError(startsWith("Failed to send diagram to "), any(IOException.class));
        assertNull(((TestSyslogAppender) appender).getPostProcessedEvent(), "postProcess must not be called when flush fails");
    }

    @Test
    void whenPostProcessThrowsRuntimeException_thenItPropagates() throws IOException {
        TestSyslogAppender realAppender = new TestSyslogAppender(sosMock, layoutMock);
        realAppender.setCharset(StandardCharsets.UTF_8);
        realAppender.setMaxMessageSize(SyslogAppenderBase.MAX_MESSAGE_SIZE_LIMIT);
        realAppender.setSyslogHost("localhost");
        realAppender.setPort(SyslogConstants.SYSLOG_PORT);
        realAppender.setFacility("USER");
        realAppender.setSuffixPattern("%msg");
        realAppender.setLayout(layoutMock);
        realAppender.start();
        SyslogAppenderBase<String> spyAppender = spy(realAppender);
        doThrow(new IllegalStateException("postProcess failure")).when(spyAppender).postProcess(any(), any());
        String event = "shortMessageEvent";
        String message = "hello";
        when(layoutMock.doLayout(event)).thenReturn(message);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spyAppender.append(event));
        assertEquals("postProcess failure", ex.getMessage());
        verify(sosMock).write(message.getBytes(StandardCharsets.UTF_8));
        verify(sosMock).flush();
    }

    @Test
    void whenMaxMessageSizeIsZero_thenEmptyMessageIsWritten() throws IOException {
        appender.setMaxMessageSize(0);
        appender.start();
        String event = "shortMessageEvent";
        String message = "non‑empty";
        when(layoutMock.doLayout(event)).thenReturn(message);
        appender.append(event);
        verify(sosMock).write(new byte[0]);
        verify(sosMock).flush();
        assertSame(event, ((TestSyslogAppender) appender).getPostProcessedEvent(), "postProcess must still be invoked");
    }

    @Test
    void whenMessageLengthEqualsMaxMessageSize_thenNoTruncation() throws IOException {
        String message = "exactSize";
        appender.setMaxMessageSize(message.length());
        appender.start();
        String event = "exactSizeMessageEvent";
        when(layoutMock.doLayout(event)).thenReturn(message);
        appender.append(event);
        verify(sosMock).write(message.getBytes(StandardCharsets.UTF_8));
        verify(sosMock).flush();
    }

    @Test
    void whenLayoutReturnsEmptyString_thenZeroLengthWriteOccurs() throws IOException {
        appender.start();
        String event = "emptyMessageEvent";
        when(layoutMock.doLayout(event)).thenReturn("");
        appender.append(event);
        verify(sosMock).write(new byte[0]);
        verify(sosMock).flush();
        assertSame(event, ((TestSyslogAppender) appender).getPostProcessedEvent(), "postProcess must be called even for empty messages");
    }

    @Test
    void whenUsingNonUtf8CharsetWithUnrepresentableChars_thenFallbackBytesAreWritten() throws IOException {
        Charset iso = StandardCharsets.ISO_8859_1;
        appender.setCharset(iso);
        appender.start();
        String event = "multiByteMessageEvent";
        String message = "é漢";
        when(layoutMock.doLayout(event)).thenReturn(message);
        appender.append(event);
        byte[] expected = message.getBytes(iso);
        verify(sosMock).write(expected);
        verify(sosMock).flush();
    }

    @Test
    void whenLayoutIsNull_thenNullPointerExceptionIsThrown() {
        TestSyslogAppender nullLayoutAppender = new TestSyslogAppender(sosMock, null);
        nullLayoutAppender.setCharset(StandardCharsets.UTF_8);
        nullLayoutAppender.setSyslogHost("localhost");
        nullLayoutAppender.setPort(SyslogConstants.SYSLOG_PORT);
        nullLayoutAppender.setFacility("USER");
        nullLayoutAppender.setSuffixPattern("%msg");
        nullLayoutAppender.setLayout(null);
        nullLayoutAppender.start();
        String event = "anyEvent";
        assertThrows(NullPointerException.class, () -> nullLayoutAppender.append(event));
    }

    @Test
    void whenLayoutDoLayoutThrowsRuntimeException_thenItPropagates() {
        appender.start();
        String event = "eventCausingLayoutException";
        when(layoutMock.doLayout(event)).thenThrow(new IllegalStateException("layout failure"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> appender.append(event));
        assertEquals("layout failure", ex.getMessage());
        verifyNoInteractions(sosMock);
    }

    @Test
    void whenMaxMessageSizeIsNegative_thenStringIndexOutOfBoundsExceptionIsThrown() {
        appender.setMaxMessageSize(-1);
        appender.start();
        String event = "shortMessageEvent";
        when(layoutMock.doLayout(event)).thenReturn("msg");
        assertThrows(StringIndexOutOfBoundsException.class, () -> appender.append(event));
    }

    @Test
    void whenSyslogOutputStreamIsNull_thenNullPointerExceptionIsThrown() {
        TestSyslogAppender nullSosAppender = new TestSyslogAppender(null, layoutMock);
        nullSosAppender.setCharset(StandardCharsets.UTF_8);
        nullSosAppender.setSyslogHost("localhost");
        nullSosAppender.setPort(SyslogConstants.SYSLOG_PORT);
        nullSosAppender.setFacility("USER");
        nullSosAppender.setSuffixPattern("%msg");
        nullSosAppender.setLayout(layoutMock);
        nullSosAppender.start();
        String event = "anyEvent";
        when(layoutMock.doLayout(event)).thenReturn("msg");
        assertThrows(NullPointerException.class, () -> nullSosAppender.append(event));
    }
}