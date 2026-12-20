package ch.qos.logback.core.util;

import java.io.Closeable;
import java.io.IOException;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link CloseUtil#closeQuietly(Closeable)}.
 */
public class CloseUtil_closeQuietly_1_SBDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Passing null must not throw any exception.
        // Cast to Closeable to avoid ambiguity with the Socket/ServerSocket overloads.
        CloseUtil.closeQuietly((Closeable) null);

        // 2. A well‑behaved Closeable should have its close() method invoked exactly once.
        Closeable normalCloseable = Mockito.mock(Closeable.class);
        CloseUtil.closeQuietly(normalCloseable);
        Mockito.verify(normalCloseable, Mockito.times(1)).close();

        // 3. A Closeable that throws IOException on close must not propagate the exception.
        Closeable faultyCloseable = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("simulated failure")).when(faultyCloseable).close();

        // The method should swallow the IOException, so no exception is expected here.
        CloseUtil.closeQuietly(faultyCloseable);
        Mockito.verify(faultyCloseable, Mockito.times(1)).close();
    }
}
