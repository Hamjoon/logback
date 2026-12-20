package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.io.Closeable;
import java.io.IOException;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class CloseUtil_closeQuietly_1_SBTest {

    @Test
    public void testCloseQuietly() {
        // 1. Null argument – should simply return without throwing.
        // Cast null to Closeable to avoid ambiguity with Socket/ServerSocket overloads.
        CloseUtil.closeQuietly((Closeable) null);

        // 2. Normal close – verify that close() is invoked exactly once.
        Closeable normalCloseable = Mockito.mock(Closeable.class);
        CloseUtil.closeQuietly(normalCloseable);
        Mockito.verify(normalCloseable, Mockito.times(1)).close();

        // 3. Close that throws IOException – the exception must be swallowed.
        Closeable exceptionCloseable = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("simulated IO error"))
               .when(exceptionCloseable).close();

        // The method should not propagate the IOException.
        try {
            CloseUtil.closeQuietly(exceptionCloseable);
        } catch (Exception e) {
            fail("closeQuietly should swallow IOException, but threw: " + e);
        }

        // Verify that close() was still called despite the exception.
        Mockito.verify(exceptionCloseable, Mockito.times(1)).close();
    }
}
