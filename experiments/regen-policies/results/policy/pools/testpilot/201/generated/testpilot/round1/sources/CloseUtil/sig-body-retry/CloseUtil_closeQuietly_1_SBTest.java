package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.Closeable;
import java.io.IOException;

/**
 * Tests for {@link CloseUtil#closeQuietly(Closeable)}.
 */
public class CloseUtil_closeQuietly_1_SBTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Normal close – the close method should be invoked exactly once.
        Closeable normalCloseable = Mockito.mock(Closeable.class);
        CloseUtil.closeQuietly(normalCloseable);
        Mockito.verify(normalCloseable, Mockito.times(1)).close();

        // 2. Null argument – should be a no‑op and must not throw any exception.
        // Cast null to Closeable to avoid ambiguity with other overloads (Socket, ServerSocket).
        try {
            CloseUtil.closeQuietly((Closeable) null);
        } catch (Exception e) {
            fail("closeQuietly(null) should not throw, but threw: " + e);
        }

        // 3. Closeable that throws IOException – the exception must be swallowed.
        Closeable throwingCloseable = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("simulated IO error"))
               .when(throwingCloseable).close();

        try {
            CloseUtil.closeQuietly(throwingCloseable);
        } catch (Exception e) {
            fail("closeQuietly should swallow IOException, but threw: " + e);
        }
        // Verify that close() was still called despite the exception.
        Mockito.verify(throwingCloseable, Mockito.times(1)).close();
    }
}
