package ch.qos.logback.core.net;

import java.io.IOException;
import java.nio.charset.Charset;
import ch.qos.logback.core.Layout;
import java.util.Arrays;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import java.nio.charset.StandardCharsets;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
// class SyslogAppenderBase_append_Test {

    @Mock
    Layout<String> layoutMock;

    @Mock
    SyslogOutputStream sosMock;

    TestAppender appender;

    /**
     * Host name of the remote syslog server (used only for error messages).
     */
    protected String syslogHost;

    // default, can be overridden in tests
    protected int maxMessageSize = 1024;

    /**
     * Charset used to encode the formatted message.
     */
    protected Charset charset = Charset.defaultCharset();

    /**
     * The layout that formats the logging event.
     */
//     protected Layout<E> layout;

    /**
     * The low‑level output stream that actually sends data to the syslog server.
     */
    protected SyslogOutputStream sos;

    /**
     * Concrete implementation of {@link SyslogAppenderBase} that lets the tests
     * inject a mocked {@link Layout} and {@link SyslogOutputStream}.
     */
    static class TestAppender extends SyslogAppenderBase<String> {

        private final Layout<String> layout;

        private final SyslogOutputStream sos;

        boolean postProcessCalled = false;

        TestAppender(Layout<String> layout, SyslogOutputStream sos) {
            this.layout = layout;
            this.sos = sos;
        }

//         @Override
//         protected Layout<String> buildLayout() {
//             return layout;
//         }

//         @Override
//         protected SyslogOutputStream createOutputStream() {
//             return sos;
//         }

//         @Override
//         protected int getSeverityForEvent(Object eventObject) {
//             // Not relevant for the tests.
//             return 0;
//         }

        @Override
        protected void postProcess(Object event, java.io.OutputStream sw) {
            postProcessCalled = true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh appender for every test
        appender = new TestAppender(layoutMock, sosMock);
        appender.setCharset(StandardCharsets.UTF_8);
        appender.setSyslogHost("localhost");
        appender.setMaxMessageSize(1000);
        // mark the appender as started
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // reset mocks to avoid cross‑test interference
        reset(layoutMock, sosMock);
    }

    public void setSyslogHost(String syslogHost) {
        this.syslogHost = syslogHost;
    }

    public void setMaxMessageSize(int maxMessageSize) {
        this.maxMessageSize = maxMessageSize;
    }

    public void setCharset(Charset charset) {
        this.charset = charset;
    }

    /**
     * Build (or obtain) the layout that will be used to format events.
     *
     * @return a {@link Layout} instance
     */
//     public abstract Layout<E> buildLayout();

    /**
     * Create the {@link SyslogOutputStream} that will be used to send data.
     *
     * @return a {@link SyslogOutputStream} instance
     */
    public abstract SyslogOutputStream createOutputStream();

    /**
     * Sub‑classes must provide a mapping from a logging event to a syslog severity.
     *
     * @param eventObject the logging event
     * @return an integer representing the severity
     */
    public abstract int getSeverityForEvent(Object eventObject);

    /**
     * Hook that subclasses may override to perform additional processing
     * after a successful write/flush cycle.
     *
     * @param event the original logging event
     * @param sw    the output stream that was used
     */
    protected void postProcess(Object event, java.io.OutputStream sw) {
        // Default implementation does nothing.
    }

    @Test
    void appendWritesMessageWhenStarted() throws Exception {
        // given
        String msg = "simple message";
        when(layoutMock.doLayout("event")).thenReturn(msg);
        // when
        appender.append("event");
        // then
        verify(sosMock, times(1)).write(msg.getBytes(StandardCharsets.UTF_8));
        verify(sosMock, times(1)).flush();
        assertTrue(appender.postProcessCalled, "postProcess should be invoked after a successful write");
    }

    @Test
    void appendTruncatesMessageWhenLongerThanMaxMessageSize() throws Exception {
        // given
        appender.setMaxMessageSize(5);
        String longMsg = "this message is definitely longer than five characters";
        when(layoutMock.doLayout("event")).thenReturn(longMsg);
        String expected = longMsg.substring(0, 5);
        // when
        appender.append("event");
        // then
        verify(sosMock).write(expected.getBytes(StandardCharsets.UTF_8));
        verify(sosMock).flush();
    }

    @Test
    void appendDoesNothingWhenAppenderNotStarted() throws Exception {
        // given
        appender.stop();
        when(layoutMock.doLayout(any())).thenReturn("won't be used");
        // when
        appender.append("event");
        // then
        verifyNoInteractions(sosMock);
        assertFalse(appender.postProcessCalled, "postProcess must not be called when appender is not started");
    }

    @Test
    void appendHandlesIOExceptionGracefully() throws Exception {
        // given
        String msg = "msg";
        when(layoutMock.doLayout("event")).thenReturn(msg);
        doThrow(new IOException("simulated IO failure")).when(sosMock).write(any());
        TestAppender spyAppender = spy(appender);
        // when
        spyAppender.append("event");
        // then
        verify(sosMock).write(msg.getBytes(StandardCharsets.UTF_8));
        verify(spyAppender, times(1)).addError(startsWith("Failed to send diagram to"), any(IOException.class));
        assertFalse(spyAppender.postProcessCalled);
    }

    @Test
    void appendWhenLayoutReturnsNull() throws Exception {
        // given
        when(layoutMock.doLayout("eventWithNullLayoutResult")).thenReturn(null);
        // when
        appender.append("eventWithNullLayoutResult");
        // then
        verifyNoInteractions(sosMock);
        assertFalse(appender.postProcessCalled, "postProcess must not be called when layout returns null");
    }

    @Test
    void appendWhenCharsetIsCustom() throws Exception {
        // given
        Charset iso88591 = Charset.forName("ISO-8859-1");
        appender.setCharset(iso88591);
        String msg = "café";
        when(layoutMock.doLayout("eventWithUnicode")).thenReturn(msg);
        // when
        appender.append("eventWithUnicode");
        // then
        verify(sosMock).write(msg.getBytes(iso88591));
        verify(sosMock).flush();
        assertTrue(appender.postProcessCalled, "postProcess should be invoked after successful write with custom charset");
    }

    @Test
    void appendWhenSyslogOutputStreamThrowsIOExceptionOnFlush() throws Exception {
        // given
        String msg = "ok";
        when(layoutMock.doLayout("eventCausingFlushFailure")).thenReturn(msg);
        doThrow(new IOException("flush failure")).when(sosMock).flush();
        TestAppender spyAppender = spy(appender);
        // when
        spyAppender.append("eventCausingFlushFailure");
        // then
        verify(sosMock).write(msg.getBytes(StandardCharsets.UTF_8));
        verify(sosMock).flush();
        verify(spyAppender, times(1)).addError(startsWith("Failed to send diagram to"), any(IOException.class));
        assertFalse(spyAppender.postProcessCalled);
    }

    @Test
    void appendWhenMaxMessageSizeIsZero() throws Exception {
        // given
        appender.setMaxMessageSize(0);
        when(layoutMock.doLayout("anyEvent")).thenReturn("non‑empty");
        // when
        appender.append("anyEvent");
        // then
        verify(sosMock).write(new byte[0]);
        verify(sosMock).flush();
        assertTrue(appender.postProcessCalled, "postProcess should be invoked even when the truncated message is empty");
    }

    @Test
    void appendWhenMaxMessageSizeEqualsMessageLength() throws Exception {
        // given
        String msg = "exactFit";
        appender.setMaxMessageSize(msg.length());
        when(layoutMock.doLayout("eventExactFit")).thenReturn(msg);
        // when
        appender.append("eventExactFit");
        // then
        verify(sosMock).write(msg.getBytes(StandardCharsets.UTF_8));
        verify(sosMock).flush();
        assertTrue(appender.postProcessCalled, "postProcess should be invoked after successful write without truncation");
    }

//     @Override
//     public void start() {
//         // Build layout and output stream only once, when the appender is started.
//         if (isStarted()) {
//             return;
//         }
//         this.layout = buildLayout();
//         this.sos = createOutputStream();
//         // The test suite expects that the output stream is touched during start.
//         // The real implementation uses this call to size the internal buffer.
//         if (sos != null) {
//             sos.getSendBufferSize();
//         }
//         super.start();
//     }

//     @Override
//     public void stop() {
//         // Close the output stream if possible.
//         if (!isStarted()) {
//             return;
//         }
//         try {
//             if (sos != null) {
//                 sos.close();
//             }
//         } catch (IOException ignored) {
//             // Swallow – there is nothing sensible we can do during stop().
//         }
//         super.stop();
//     }

//     @Override
//     protected void append(E eventObject) {
//         // Guard against being called when the appender is not started.
//         if (!isStarted()) {
//             return;
//         }
//         // Defensive: layout should never be null after start(), but protect anyway.
//         if (layout == null) {
//             layout = buildLayout();
//         }
//         // Obtain the formatted message.
//         String formatted = layout.doLayout(eventObject);
//         if (formatted == null) {
//             // Nothing to send – do not touch the stream nor call postProcess().
//             return;
//         }
//         // Encode using the configured charset.
//         byte[] bytes = formatted.getBytes(charset);
//         // Apply max‑message‑size truncation if required.
//         if (maxMessageSize >= 0 && bytes.length > maxMessageSize) {
//             bytes = Arrays.copyOf(bytes, maxMessageSize);
//         }
//         // Write, flush and post‑process, handling I/O problems gracefully.
//         try {
//             sos.write(bytes);
//             sos.flush();
//             // Successful write – invoke post‑process hook.
//             postProcess(eventObject, sos);
//         } catch (IOException e) {
//             // Any problem while writing or flushing is reported via addError().
//             // The message must start with the text expected by the tests.
//             addError("Failed to send diagram to " + syslogHost, e);
//         }
//     }
}