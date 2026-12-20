package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class OutputStreamAppender_closeOutputStream_6_SDTest {

    @Test
    public void testCloseOutputStream() throws Exception {
        // -----------------------------------------------------------------
        // Prepare an appender with a simple status manager so we can inspect
        // any ErrorStatus that may be added.
        // -----------------------------------------------------------------
        OutputStreamAppender<Object> appender = new OutputStreamAppender<>();
        BasicStatusManager statusManager = new BasicStatusManager();
        ContextBase context = new ContextBase();
        context.setStatusManager(statusManager);
        appender.setContext(context);

        // -----------------------------------------------------------------
        // Helper to set the protected 'outputStream' field via reflection.
        // -----------------------------------------------------------------
        Field outField = OutputStreamAppender.class.getDeclaredField("outputStream");
        outField.setAccessible(true);

        // -----------------------------------------------------------------
        // 1) Normal close – the stream closes without exception.
        // -----------------------------------------------------------------
        OutputStream normalStream = Mockito.mock(OutputStream.class);
        outField.set(appender, normalStream);

        // invoke the protected method
        OutputStreamAppender.class
                .getDeclaredMethod("closeOutputStream")
                .invoke(appender);

        // after a successful close the field must be null and no error status added
        assertNull("outputStream should be cleared after successful close", outField.get(appender));
        assertTrue("No error status should be recorded for a successful close",
                statusManager.getCopyOfStatusList().stream()
                        .noneMatch(s -> s instanceof ErrorStatus));

        // -----------------------------------------------------------------
        // 2) Exceptional close – the stream throws IOException.
        // -----------------------------------------------------------------
        // reset status manager to isolate the second scenario
        statusManager = new BasicStatusManager();
        context.setStatusManager(statusManager);
        OutputStream failingStream = Mockito.mock(OutputStream.class);
        Mockito.doThrow(new IOException("boom")).when(failingStream).close();

        outField.set(appender, failingStream);

        OutputStreamAppender.class
                .getDeclaredMethod("closeOutputStream")
                .invoke(appender);

        // the field must still be cleared even when close() fails
        assertNull("outputStream should be cleared after failed close", outField.get(appender));

        // an ErrorStatus with the expected message must have been added
        List<Status> statuses = statusManager.getCopyOfStatusList();
        assertEquals("Exactly one status should be recorded", 1, statuses.size());
        assertTrue("Recorded status should be an ErrorStatus", statuses.get(0) instanceof ErrorStatus);
        assertThat("Error message should mention closing failure",
                statuses.get(0).getMessage(),
                Matchers.containsString("Failed to close output stream"));
    }
}
