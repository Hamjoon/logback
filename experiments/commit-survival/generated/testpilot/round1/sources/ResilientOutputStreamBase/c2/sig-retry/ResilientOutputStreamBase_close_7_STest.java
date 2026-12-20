package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class ResilientOutputStreamBase_close_7_STest {

    @Test
    public void testClose() throws Exception {
        // -------------------------------------------------
        // 1) Normal close – underlying stream is closed and no error is reported
        // -------------------------------------------------
        // Mocks
        Context context1 = Mockito.mock(Context.class);
        StatusManager statusManager1 = Mockito.mock(StatusManager.class);
        Mockito.when(context1.getStatusManager()).thenReturn(statusManager1);
        OutputStream os1 = Mockito.mock(OutputStream.class);

        // Concrete instance of the abstract class – implement the only abstract method
        ResilientOutputStreamBase ros1 = new ResilientOutputStreamBase() {
            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                // This method is never called in this test because we inject the stream via reflection.
                return null;
            }
        };
        ros1.setContext(context1);

        // Inject the mocked OutputStream via reflection
        Field outField = ResilientOutputStreamBase.class.getDeclaredField("outputStream");
        outField.setAccessible(true);
        outField.set(ros1, os1);

        // Invoke close()
        ros1.close();

        // Verify that the underlying stream was closed exactly once
        Mockito.verify(os1, Mockito.times(1)).close();
        // Verify that no error status was added
        Mockito.verify(statusManager1, Mockito.never()).add(Mockito.any(ErrorStatus.class));

        // -------------------------------------------------
        // 2) Exceptional close – IOException is thrown and an ErrorStatus is recorded
        // -------------------------------------------------
        // Mocks for the second scenario
        Context context2 = Mockito.mock(Context.class);
        StatusManager statusManager2 = Mockito.mock(StatusManager.class);
        Mockito.when(context2.getStatusManager()).thenReturn(statusManager2);
        OutputStream os2 = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom")).when(os2).close();

        // New instance – again implement the abstract method
        ResilientOutputStreamBase ros2 = new ResilientOutputStreamBase() {
            @Override
            protected OutputStream openNewOutputStream() throws IOException {
                // Not used; we inject the mock directly.
                return null;
            }
        };
        ros2.setContext(context2);
        outField.set(ros2, os2);

        // Invoke close() – should not propagate the IOException
        ros2.close();

        // Verify that close() was attempted on the underlying stream
        Mockito.verify(os2, Mockito.times(1)).close();

        // Capture the status that was added to the manager
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        Mockito.verify(statusManager2).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();

        // The status must be an ErrorStatus and contain a message about closing
        assertTrue("Expected an ErrorStatus", captured instanceof ErrorStatus);
        assertThat(captured.getMessage(), containsString("close"));
    }
}
