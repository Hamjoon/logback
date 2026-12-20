package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;

/**
 * Tests for {@link SyslogAppenderBase#append(Object)}.
 */
public class SyslogAppenderBase_append_2_SBTest {

    /**
     * Concrete subclass exposing the protected members of {@link SyslogAppenderBase}
     * so that the test can configure them.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        boolean postProcessCalled = false;

        @Override
        protected void postProcess(Object eventObject, OutputStream outputStream) {
            postProcessCalled = true;
        }

        // expose setters for the protected fields
        void setLayout(Layout<Object> layout) {
            this.layout = layout;
        }

        void setMaxMessageSize(int size) {
            this.maxMessageSize = size;
        }

        void setCharset(String charset) {
            this.charset = charset;
        }

        void setSos(OutputStream sos) {
            this.sos = sos;
        }

        // expose the started flag via start()
        @Override
        public void start() {
            super.start();
        }
    }

    @Test
    public void testAppend() throws IOException {
        // Mocks
        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);
        OutputStream sos = Mockito.mock(OutputStream.class);

        // Very long message (2000 'a's)
        String longMessage = new String(new char[2000]).replace('\0', 'a');
        Mockito.when(layout.doLayout(Mockito.any())).thenReturn(longMessage);

        // Create appender and configure it
        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setLayout(layout);
        appender.setMaxMessageSize(1000);               // truncate to 1000 bytes
        appender.setCharset(CoreConstants.UTF_8);       // UTF‑8 charset
        appender.setSos(sos);

        // -----------------------------------------------------------------
        // 1. When the appender is NOT started, append must be a no‑op.
        // -----------------------------------------------------------------
        appender.append(new Object());
        Mockito.verifyNoInteractions(sos);
        assertFalse("postProcess must not be called when not started", appender.postProcessCalled);

        // -----------------------------------------------------------------
        // 2. When started, the message should be truncated, written and flushed,
        //    and postProcess must be invoked.
        // -----------------------------------------------------------------
        Mockito.reset(sos);
        appender.start();               // marks the appender as started
        appender.append(new Object());

        // Verify that only the first 1000 characters were written
        byte[] expectedBytes = longMessage.substring(0, 1000).getBytes(Charset.forName(CoreConstants.UTF_8));
        Mockito.verify(sos).write(Mockito.eq(expectedBytes));
        Mockito.verify(sos).flush();

        // Verify that postProcess was called exactly once
        assertTrue("postProcess should be called after a successful append", appender.postProcessCalled);
    }
}
