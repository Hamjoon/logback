package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;

/**
 * Tests the {@link ResilientOutputStreamBase#close()} implementation.
 */
public class ResilientOutputStreamBase_close_7_SBTest {

    @Test
    public void testClose() throws Exception {
        // Create a mock OutputStream to verify that close() is delegated.
        OutputStream mockOs = Mockito.mock(OutputStream.class);

        // Instantiate a concrete subclass of the abstract ResilientOutputStreamBase.
        // Only the abstract openNewOutputStream() method needs to be supplied.
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                // Not needed for this test – the stream is injected via reflection.
                return null;
            }
        };

        // Use reflection to inject the mock OutputStream into the protected 'os' field.
        Field osField = ResilientOutputStreamBase.class.getDeclaredField("os");
        osField.setAccessible(true);
        osField.set(ros, mockOs);

        // Invoke close() – the mock's close() should be called exactly once.
        ros.close();
        Mockito.verify(mockOs, Mockito.times(1)).close();

        // Reset the field to null and call close() again; it should be a no‑op and not throw.
        osField.set(ros, null);
        ros.close(); // should not throw any exception

        // Verify that no further interactions with the mock occurred.
        Mockito.verifyNoMoreInteractions(mockOs);
    }
}
