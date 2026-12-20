package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.io.Closeable;
import java.io.IOException;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CloseUtil#closeQuietly(Closeable)}.
 */
public class CloseUtil_closeQuietly_1_SDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1) Closeable whose close() throws an IOException – the exception must be suppressed.
        Closeable throwingCloseable = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("simulated IO failure")).when(throwingCloseable).close();

        // The method should swallow the IOException and not re‑throw it.
        CloseUtil.closeQuietly(throwingCloseable);

        // Verify that close() was indeed invoked exactly once.
        Mockito.verify(throwingCloseable, Mockito.times(1)).close();

        // 2) Closeable that closes without incident – should also be invoked exactly once.
        Closeable normalCloseable = Mockito.mock(Closeable.class);
        CloseUtil.closeQuietly(normalCloseable);
        Mockito.verify(normalCloseable, Mockito.times(1)).close();
    }
}
