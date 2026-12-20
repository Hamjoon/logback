package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import java.io.IOException;
import java.net.InetAddress;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_append_3_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} that
     * records whether {@code write(E)} was invoked.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        boolean writeCalled = false;
        String writtenEvent = null;

        @Override
        protected void write(String event) throws IOException {
            writeCalled = true;
            writtenEvent = event;
        }

        // -----------------------------------------------------------------
        // Abstract methods required by AbstractSocketAppender – they are not
        // used by the test, so we return harmless dummy values.
        // -----------------------------------------------------------------
        @Override
        protected String getPST() {
            // The actual value is irrelevant for this test.
            return null;
        }

        // The following methods are concrete in AbstractSocketAppender,
        // therefore they are *not* abstract and do not need the @Override
        // annotation. They are provided only to keep the test code clear.
        public String getRemoteHost() {
            return "localhost";
        }

        public int getPort() {
            return 0;
        }

        public InetAddress getRemoteAddress() {
            return null;
        }

        public int getRemotePort() {
            return 0;
        }
    }

    @Test
    public void testAppend() {
        TestAppender appender = new TestAppender();

        // 1. When the appender is NOT started, append must NOT invoke write().
        appender.append("first");
        assertFalse("write() must not be called before the appender is started",
                appender.writeCalled);

        // Reset the flag for the next phase.
        appender.writeCalled = false;
        appender.writtenEvent = null;

        // 2. Start the appender and verify that append delegates to write().
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        appender.append("second");
        assertTrue("write() must be called after the appender is started",
                appender.writeCalled);
        assertEquals("The event passed to write() must be the same as the one supplied to append()",
                "second", appender.writtenEvent);
    }
}
