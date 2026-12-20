package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.IncludeAction;
import java.io.IOException;
import java.io.InputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IncludeAction_close_2_SBTest {

    @Test
    public void testClose() throws IOException {
        IncludeAction action = new IncludeAction();

        // 1. Verify that close(null) does not throw any exception.
        try {
            action.close(null);
        } catch (Exception e) {
            fail("close(null) should not throw any exception, but threw: " + e);
        }

        // 2. Verify that close on a normal InputStream calls InputStream.close().
        InputStream normalStream = mock(InputStream.class);
        try {
            action.close(normalStream);
        } catch (Exception e) {
            fail("close(normalStream) should not throw any exception, but threw: " + e);
        }
        verify(normalStream, times(1)).close();

        // 3. Verify that an IOException thrown by InputStream.close() is swallowed.
        InputStream throwingStream = mock(InputStream.class);
        try {
            doThrow(new IOException("simulated IO error")).when(throwingStream).close();
        } catch (Exception e) {
            // Mockito setup should not fail
            fail("Mockito setup failed: " + e);
        }

        // The method should not propagate the IOException.
        try {
            action.close(throwingStream);
        } catch (Exception e) {
            fail("close(throwingStream) should swallow IOException, but threw: " + e);
        }
        // Ensure close was still attempted.
        verify(throwingStream, times(1)).close();
    }
}
