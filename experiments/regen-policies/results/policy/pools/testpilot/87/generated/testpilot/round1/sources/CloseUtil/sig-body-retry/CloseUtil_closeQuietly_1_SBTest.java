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
    public void testCloseQuietly() {
        // 1. Passing null must not throw any exception.
        // Cast null to Closeable to avoid ambiguity with other overloads (Socket, ServerSocket).
        CloseUtil.closeQuietly((Closeable) null);

        // 2. A normal Closeable should have its close() method invoked exactly once.
        Closeable normalCloseable = Mockito.mock(Closeable.class);
        CloseUtil.closeQuietly(normalCloseable);
        Mockito.verify(normalCloseable, Mockito.times(1)).close();

        // 3. If close() throws an IOException, closeQuietly must swallow it and not re‑throw.
        Closeable throwingCloseable = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("simulated IO failure"))
               .when(throwingCloseable).close();

        // No exception should escape this call.
        CloseUtil.closeQuietly(throwingCloseable);
        Mockito.verify(throwingCloseable, Mockito.times(1)).close();
    }
}
