package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class SyslogAppenderBase_postProcess_3_STest {

    @Test
    public void testPostProcess() throws Exception {
        // Create a concrete SyslogAppenderBase instance (append is a no‑op)
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for this test
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity; the actual value is irrelevant for this test
                return 0;
            }
        };

        // Prepare a dummy event and an output stream to capture the post‑process output
        Object dummyEvent = new Object();
        OutputStream out = new ByteArrayOutputStream();

        // Invoke the protected method (accessible because the test class is in the same package)
        appender.postProcess(dummyEvent, out);

        // Verify that the line separator defined by CoreConstants was written
        String written = out.toString();
        assertEquals("postProcess should write a line separator",
                CoreConstants.LINE_SEPARATOR, written);
    }
}
