package ch.qos.logback.core.util;

import java.io.Closeable;
import java.io.IOException;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CloseUtil#closeQuietly(Closeable)}.
 */
public class CloseUtil_closeQuietly_1_SDTest {

    @Test
    public void testCloseQuietly() {
        // 1. Passing a null reference must be a no‑op and must not throw.
        // Cast null to Closeable to avoid ambiguity with other overloads.
        CloseUtil.closeQuietly((Closeable) null);

        // 2. A normal Closeable should have its close() method invoked.
        Closeable normal = Mockito.mock(Closeable.class);
        CloseUtil.closeQuietly(normal);
        Mockito.verify(normal, Mockito.times(1)).close();

        // 3. If close() throws an IOException, the exception must be suppressed.
        Closeable throwing = Mockito.mock(Closeable.class);
        // Configure the mock to throw an IOException when close() is called.
        Mockito.doThrow(new IOException("simulated IO failure"))
               .when(throwing).close();

        // The method under test should swallow the IOException.
        CloseUtil.closeQuietly(throwing);
        Mockito.verify(throwing, Mockito.times(1)).close();
    }
}
