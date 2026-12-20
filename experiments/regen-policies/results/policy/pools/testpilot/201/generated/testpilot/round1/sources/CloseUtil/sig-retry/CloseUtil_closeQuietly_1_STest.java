package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.Closeable;
import java.io.IOException;

/**
 * Tests for {@link CloseUtil#closeQuietly(Closeable)}.
 */
public class CloseUtil_closeQuietly_1_STest {

    @Test
    public void testCloseQuietly() throws IOException {
        // 1. Normal closeable – close() should be invoked exactly once.
        Closeable normal = Mockito.mock(Closeable.class);
        CloseUtil.closeQuietly(normal);
        Mockito.verify(normal, Mockito.times(1)).close();

        // 2. Closeable that throws IOException – the exception must be swallowed.
        Closeable throwing = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("boom")).when(throwing).close();
        // No exception should propagate out of closeQuietly
        CloseUtil.closeQuietly(throwing);
        // Verify that close() was still called despite the exception.
        Mockito.verify(throwing, Mockito.times(1)).close();

        // 3. Null argument – should be a no‑op and not throw.
        // Cast null to Closeable to avoid ambiguous overload resolution.
        CloseUtil.closeQuietly((Closeable) null);
        // If we reach this point, no exception was thrown, which is the expected behaviour.
    }
}
