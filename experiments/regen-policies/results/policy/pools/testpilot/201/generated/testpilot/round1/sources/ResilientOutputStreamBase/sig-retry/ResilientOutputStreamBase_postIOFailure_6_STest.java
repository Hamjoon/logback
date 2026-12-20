package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class ResilientOutputStreamBase_postIOFailure_6_STest {

    @Test
    public void testPostIOFailure() throws Exception {
        // ------------------------------------------------------------
        // Arrange – mock Context and StatusManager
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // ------------------------------------------------------------
        // Create a concrete instance of the abstract class
        // ------------------------------------------------------------
        ResilientOutputStreamBase ros = new ResilientOutputStreamBase() {
            @Override
            public String getName() {
                return "myStream";
            }

            @Override
            public void write(int b) {
                // no‑op for the test
            }

            @Override
            public void write(byte[] b) {
                // no‑op for the test
            }

            @Override
            public void write(byte[] b, int off, int len) {
                // no‑op for the test
            }

            @Override
            public void flush() {
                // no‑op for the test
            }

            @Override
            public void close() {
                // no‑op for the test
            }

            @Override
            protected java.io.OutputStream openNewOutputStream() throws IOException {
                // Return a harmless stream – the test never actually writes to it
                return new ByteArrayOutputStream();
            }
        };
        ros.setContext(mockContext); // inject the mocked context

        // ------------------------------------------------------------
        // Act – invoke postIOFailure with a sample IOException
        // ------------------------------------------------------------
        IOException firstEx = new IOException("boom");
        ros.postIOFailure(firstEx);

        // ------------------------------------------------------------
        // Assert – an ErrorStatus containing the stream name is added
        // ------------------------------------------------------------
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(mockStatusManager).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertTrue("Captured status should be an ErrorStatus", captured instanceof ErrorStatus);
        assertThat(captured.getMessage(),
                containsString("IO failure while writing to myStream"));

        // ------------------------------------------------------------
        // Now verify the quiet‑mode behaviour (no status should be added)
        // ------------------------------------------------------------
        // Reset the mock to clear previous interactions
        Mockito.reset(mockStatusManager);

        // Flip the protected isQuiet flag to true via reflection
        Field quietField = ResilientOutputStreamBase.class.getDeclaredField("isQuiet");
        quietField.setAccessible(true);
        quietField.setBoolean(ros, true);

        // Invoke again – this time nothing should be reported
        ros.postIOFailure(new IOException("another"));
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.any(Status.class));
    }
}
