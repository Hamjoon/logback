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
public class CloseUtil_closeQuietly_1_SDTest {

    @Test
    public void testCloseQuietly() {
        // 1. Normal close – no exception should be thrown and close() must be invoked.
        Closeable normalCloseable = Mockito.mock(Closeable.class);
        CloseUtil.closeQuietly(normalCloseable);
        Mockito.verify(normalCloseable, Mockito.times(1)).close();

        // 2. Close that throws IOException – the exception must be suppressed.
        Closeable throwingCloseable = Mockito.mock(Closeable.class);
        try {
            Mockito.doThrow(new IOException("simulated")).when(throwingCloseable).close();
        } catch (IOException e) {
            // This block will never be executed because doThrow does not invoke close().
        }
        // The method under test should swallow the IOException.
        CloseUtil.closeQuietly(throwingCloseable);
        Mockito.verify(throwingCloseable, Mockito.times(1)).close();

        // 3. Null argument – should be a no‑op and must not throw.
        try {
            CloseUtil.closeQuietly(null);
        } catch (Exception e) {
            fail("closeQuietly(null) should not throw any exception, but threw: " + e);
        }
    }
}
