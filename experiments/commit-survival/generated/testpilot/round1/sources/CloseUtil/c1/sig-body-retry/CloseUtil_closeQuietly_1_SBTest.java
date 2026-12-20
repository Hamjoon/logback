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
        // 1. Verify that passing null does not throw any exception.
        try {
            // Cast null to Closeable to avoid ambiguity with other overloads (Socket, ServerSocket).
            CloseUtil.closeQuietly((Closeable) null);
        } catch (Exception e) {
            fail("closeQuietly(null) should not throw, but threw: " + e);
        }

        // 2. Verify normal close operation is delegated to the Closeable.
        Closeable normalCloseable = Mockito.mock(Closeable.class);
        CloseUtil.closeQuietly(normalCloseable);
        Mockito.verify(normalCloseable, Mockito.times(1)).close();

        // 3. Verify that an IOException thrown by close() is swallowed.
        Closeable throwingCloseable = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("simulated IO error")).when(throwingCloseable).close();

        try {
            CloseUtil.closeQuietly(throwingCloseable);
            // No exception should propagate; if we reach here, the behavior is correct.
        } catch (Exception e) {
            fail("closeQuietly should swallow IOException, but threw: " + e);
        }

        // Ensure close() was still invoked even though it threw.
        Mockito.verify(throwingCloseable, Mockito.times(1)).close();
    }
}
