package ch.qos.logback.core.util;

import java.io.Closeable;
import java.io.IOException;

import org.junit.Test;
import org.mockito.Mockito;

/**
 * Tests for {@link CloseUtil#closeQuietly(Closeable)}.
 */
public class CloseUtil_closeQuietly_1_SDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // --------------------------------------------------------------------
        // 1) Closeable that throws an IOException – the exception must be
        //    suppressed and the close method must still be invoked.
        // --------------------------------------------------------------------
        Closeable throwingCloseable = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("boom")).when(throwingCloseable).close();

        // No exception should escape from closeQuietly
        CloseUtil.closeQuietly(throwingCloseable);

        // Verify that close() was indeed called
        Mockito.verify(throwingCloseable).close();

        // --------------------------------------------------------------------
        // 2) Closeable that closes without problems – closeQuietly should simply
        //    delegate to close().
        // --------------------------------------------------------------------
        Closeable normalCloseable = Mockito.mock(Closeable.class);
        // No special behaviour needed; the default mock does nothing on close()

        CloseUtil.closeQuietly(normalCloseable);
        Mockito.verify(normalCloseable).close();
    }
}
