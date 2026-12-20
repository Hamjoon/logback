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
public class CloseUtil_closeQuietly_1_SBDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Normal close – verify that close() is invoked exactly once.
        Closeable normalCloseable = Mockito.mock(Closeable.class);
        CloseUtil.closeQuietly(normalCloseable);
        Mockito.verify(normalCloseable, Mockito.times(1)).close();

        // 2. Closeable that throws IOException – the exception must be suppressed.
        Closeable throwingCloseable = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("simulated IO error"))
               .when(throwingCloseable).close();

        // The method should not propagate the exception.
        try {
            CloseUtil.closeQuietly(throwingCloseable);
        } catch (Exception e) {
            fail("closeQuietly should suppress IOException, but threw: " + e);
        }
        // Verify that close() was still called.
        Mockito.verify(throwingCloseable, Mockito.times(1)).close();

        // 3. Null argument – should be a no‑op and not throw.
        try {
            // Cast null to Closeable to avoid ambiguity with other overloads (Socket, ServerSocket).
            CloseUtil.closeQuietly((Closeable) null);
        } catch (Exception e) {
            fail("closeQuietly should handle null without throwing, but threw: " + e);
        }

        // Additional sanity check using Hamcrest (optional).
        assertThat("Test completed without unexpected exceptions", true, Matchers.is(true));
    }
}
