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
import java.nio.charset.StandardCharsets;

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
        protected void postProcess(Object eventObject, java.io.OutputStream outputStream) {
            postProcessCalled = true;
        }

        // SyslogAppenderBase is abstract – we need to provide an implementation
        // for the severity mapping. For the purpose of this test any constant is fine.
        @Override
        protected int getSeverityForEvent(Object eventObject) {
            return 0; // INFO severity (value is not relevant for this test)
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
        SyslogOutputStream sos = Mockito.mock(SyslogOutputStream.class);

        // Very long message (2000 'a's)
        String longMessage = new String(new char[2000]).replace('\0', 'a');
        Mockito.when(layout.doLayout(Mockito.any())).thenReturn(longMessage);

        // Create appender and configure it
        TestSyslogAppender appender = new TestSyslogAppender();
        appender.setLayout(layout);                         // public setter from AppenderBase
        appender.setMaxMessageSize(1000);                    // public setter from SyslogAppenderBase
        appender.setCharset(StandardCharsets.UTF_8);        // expects a Charset
        appender.setSos(sos);                                // expects a SyslogOutputStream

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
        byte[] expectedBytes = longMessage.substring(0, 1000)
                .getBytes(StandardCharsets.UTF_8);
        Mockito.verify(sos).write(Mockito.eq(expectedBytes));
        Mockito.verify(sos).flush();

        // Verify that postProcess was called exactly once
        assertTrue("postProcess should be called after a successful append", appender.postProcessCalled);
    }
}
