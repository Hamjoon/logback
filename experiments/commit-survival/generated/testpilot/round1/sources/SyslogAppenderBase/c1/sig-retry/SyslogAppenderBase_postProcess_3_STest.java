package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.OutputStream;

import static org.junit.Assert.assertArrayEquals;

/**
 * Tests the protected {@code postProcess(Object, OutputStream)} method of
 * {@link SyslogAppenderBase}. The method is expected to write the line separator
 * to the supplied {@link OutputStream} and then flush it.
 */
public class SyslogAppenderBase_postProcess_3_STest {

    @Test
    public void testPostProcess() throws Exception {
        // Create a minimal concrete subclass so we can instantiate the abstract class.
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            public void start() { /* no‑op */ }

            @Override
            public void stop() { /* no‑op */ }

            @Override
            protected void append(Object eventObject) { /* no‑op */ }

            // The abstract method that must be supplied for a concrete subclass.
            @Override
            protected Severity getSeverityForEvent(Object eventObject) {
                // For the purpose of this test any severity is fine.
                return Severity.INFO;
            }
        };

        // Mock the OutputStream that will receive the post‑processing data.
        OutputStream mockOs = Mockito.mock(OutputStream.class);

        // Invoke the protected method (accessible because the test class is in the same package).
        Object dummyEvent = new Object();
        appender.postProcess(dummyEvent, mockOs);

        // Verify that the line separator was written.
        byte[] expected = CoreConstants.LINE_SEPARATOR.getBytes();
        ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
        Mockito.verify(mockOs).write(captor.capture());
        assertArrayEquals("The written bytes must match the line separator",
                expected, captor.getValue());

        // Verify that the stream was flushed.
        Mockito.verify(mockOs).flush();
    }
}
