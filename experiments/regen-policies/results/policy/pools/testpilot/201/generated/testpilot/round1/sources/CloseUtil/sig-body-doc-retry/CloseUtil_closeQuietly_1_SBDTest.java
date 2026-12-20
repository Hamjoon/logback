package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.Closeable;
import java.io.IOException;

public class CloseUtil_closeQuietly_1_SBDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Passing null should not throw any exception.
        try {
            // Cast null to Closeable to disambiguate the overloaded methods.
            CloseUtil.closeQuietly((Closeable) null);
        } catch (Exception e) {
            fail("closeQuietly(null) should not throw, but threw: " + e);
        }

        // 2. A normal Closeable should have its close() method invoked exactly once.
        Closeable normalCloseable = Mockito.mock(Closeable.class);
        CloseUtil.closeQuietly(normalCloseable);
        Mockito.verify(normalCloseable, Mockito.times(1)).close();

        // 3. A Closeable that throws IOException should have the exception suppressed.
        Closeable throwingCloseable = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("simulated IO error")).when(throwingCloseable).close();

        try {
            CloseUtil.closeQuietly(throwingCloseable);
            // No exception should propagate.
        } catch (Exception e) {
            fail("closeQuietly should suppress IOException, but threw: " + e);
        }
        // Verify that close() was still called despite the exception.
        Mockito.verify(throwingCloseable, Mockito.times(1)).close();
    }
}
