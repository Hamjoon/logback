package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.Closeable;
import java.io.IOException;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class CloseUtil_closeQuietly_1_SBDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Normal close – verify that close() is invoked and no exception propagates.
        Closeable normalCloseable = mock(Closeable.class);
        // default behavior is doNothing, so just call the method.
        CloseUtil.closeQuietly(normalCloseable);
        verify(normalCloseable, times(1)).close();

        // 2. Closeable that throws IOException – the exception must be suppressed.
        Closeable throwingCloseable = mock(Closeable.class);
        doThrow(new IOException("simulated IO failure")).when(throwingCloseable).close();
        // The method should not re‑throw the exception.
        try {
            CloseUtil.closeQuietly(throwingCloseable);
        } catch (Exception e) {
            fail("closeQuietly should suppress IOException, but it propagated: " + e);
        }
        verify(throwingCloseable, times(1)).close();

        // 3. Null argument – should be a no‑op and not throw.
        try {
            // Cast null to Closeable to disambiguate the overloaded methods.
            CloseUtil.closeQuietly((Closeable) null);
        } catch (Exception e) {
            fail("closeQuietly should handle null without throwing, but it propagated: " + e);
        }
    }
}
