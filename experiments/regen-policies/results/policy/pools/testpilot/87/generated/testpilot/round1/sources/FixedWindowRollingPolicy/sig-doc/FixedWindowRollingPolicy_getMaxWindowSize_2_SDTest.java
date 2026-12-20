package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link FixedWindowRollingPolicy#getMaxWindowSize()}.
 */
public class FixedWindowRollingPolicy_getMaxWindowSize_2_SDTest {

    /**
     * Subclass that exposes the protected {@code getMaxWindowSize()} method.
     */
    private static class TestableFixedWindowRollingPolicy extends FixedWindowRollingPolicy {
        int publicGetMaxWindowSize() {
            return super.getMaxWindowSize();
        }
    }

    @Test
    public void testGetMaxWindowSize() {
        // ---------- default configuration ----------
        Context mockContext = Mockito.mock(Context.class);
        TestableFixedWindowRollingPolicy defaultPolicy = new TestableFixedWindowRollingPolicy();
        defaultPolicy.setContext(mockContext);
        // a simple pattern containing the %i token
        defaultPolicy.setFileNamePattern(new FileNamePattern("test.%i.log", mockContext));
        // start the policy – this triggers the calculation of maxWindowSize
        defaultPolicy.start();

        // According to Logback's FixedWindowRollingPolicy the default maxIndex is 7,
        // therefore the default maxWindowSize should be maxIndex + 1 = 8.
        assertEquals("Default maxWindowSize should be 8 (maxIndex 7 + 1)",
                8, defaultPolicy.publicGetMaxWindowSize());

        // ---------- custom maxIndex ----------
        TestableFixedWindowRollingPolicy customPolicy = new TestableFixedWindowRollingPolicy();
        customPolicy.setContext(mockContext);
        customPolicy.setMaxIndex(3); // set a custom maxIndex
        customPolicy.setFileNamePattern(new FileNamePattern("custom.%i.log", mockContext));
        customPolicy.start();

        // With maxIndex = 3 the expected maxWindowSize is 4.
        assertEquals("Custom maxWindowSize should be maxIndex + 1",
                4, customPolicy.publicGetMaxWindowSize());

        // Clean up
        defaultPolicy.stop();
        customPolicy.stop();
    }
}
