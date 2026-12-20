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
        // 1. Passing null must not throw any exception.
        // Cast null to Closeable to avoid ambiguity with other overloads (Socket, ServerSocket).
        CloseUtil.closeQuietly((Closeable) null);

        // 2. A normal Closeable should have its close() method invoked exactly once.
        Closeable normalCloseable = Mockito.mock(Closeable.class);
        CloseUtil.closeQuietly(normalCloseable);
        Mockito.verify(normalCloseable, Mockito.times(1)).close();

        // 3. A Closeable that throws IOException on close() must not propagate the exception.
        Closeable throwingCloseable = Mockito.mock(Closeable.class);
        try {
            Mockito.doThrow(new IOException("simulated IO error"))
                   .when(throwingCloseable).close();
        } catch (Exception e) {
            // Mockito's doThrow does not actually throw here; this block is just defensive.
        }
        // The call should swallow the IOException.
        CloseUtil.closeQuietly(throwingCloseable);
        Mockito.verify(throwingCloseable, Mockito.times(1)).close();
    }
}
