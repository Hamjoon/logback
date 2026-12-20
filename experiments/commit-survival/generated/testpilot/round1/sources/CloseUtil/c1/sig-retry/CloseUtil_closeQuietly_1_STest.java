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
public class CloseUtil_closeQuietly_1_STest {

    @Test
    public void testCloseQuietly() {
        // 1. Normal close – verify that close() is invoked exactly once.
        Closeable normalMock = Mockito.mock(Closeable.class);
        CloseUtil.closeQuietly(normalMock);
        Mockito.verify(normalMock, Mockito.times(1)).close();

        // 2. Closeable that throws IOException – the exception must be swallowed.
        Closeable exceptionMock = Mockito.mock(Closeable.class);
        try {
            Mockito.doThrow(new IOException("simulated IO failure"))
                   .when(exceptionMock).close();
        } catch (IOException e) {
            // This block will never be reached; the exception is only configured for the mock.
        }
        // The method should not propagate the IOException.
        try {
            CloseUtil.closeQuietly(exceptionMock);
        } catch (Exception e) {
            fail("closeQuietly should not throw any exception, but got: " + e);
        }
        Mockito.verify(exceptionMock, Mockito.times(1)).close();

        // 3. Null argument – should be a no‑op and not throw.
        try {
            // Cast null to Closeable to avoid ambiguity with other overloads (Socket, ServerSocket).
            CloseUtil.closeQuietly((Closeable) null);
        } catch (Exception e) {
            fail("closeQuietly should handle null without throwing, but got: " + e);
        }
    }
}
