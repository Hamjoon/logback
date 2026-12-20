package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.IncludeAction;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.io.InputStream;
import java.io.IOException;

public class IncludeAction_close_2_SBTest {

    @Test
    public void testClose() throws Exception {
        IncludeAction action = new IncludeAction();

        // 1. Verify that a normal InputStream is closed without exception
        InputStream normalStream = Mockito.mock(InputStream.class);
        action.close(normalStream);
        Mockito.verify(normalStream, Mockito.times(1)).close();

        // 2. Verify that a null InputStream is safely ignored (no exception)
        try {
            action.close(null);
        } catch (Exception e) {
            fail("close(null) should not throw any exception, but threw: " + e);
        }

        // 3. Verify that an IOException thrown by close() is swallowed
        InputStream throwingStream = Mockito.mock(InputStream.class);
        Mockito.doThrow(new IOException("simulated IO error")).when(throwingStream).close();

        try {
            action.close(throwingStream);
        } catch (Exception e) {
            fail("close(InputStream) should swallow IOException, but threw: " + e);
        }
        // Ensure close() was still invoked
        Mockito.verify(throwingStream, Mockito.times(1)).close();
    }
}
