package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#getFileNamePattern()}.
 */
public class RollingPolicyBase_getFileNamePattern_3_STest {

    @Test
    public void testGetFileNamePattern() {
        // Create a minimal concrete RollingPolicyBase instance.
        RollingPolicyBase rp = new RollingPolicyBase() {
            @Override
            public void rollover() {
                // no‑op for test
            }

            @Override
            public String getActiveFileName() {
                // not needed for this test
                return null;
            }
        };

        // Provide a (mock) Context – required by FileNamePattern internally.
        Context mockContext = Mockito.mock(Context.class);
        rp.setContext(mockContext);

        // Define a pattern and set it.
        String expectedPattern = "log-%d{yyyy-MM-dd}.%i.txt";
        rp.setFileNamePattern(expectedPattern);

        // Verify that getFileNamePattern returns the same string.
        assertEquals("The returned file name pattern should match the one that was set",
                     expectedPattern, rp.getFileNamePattern());
    }
}
