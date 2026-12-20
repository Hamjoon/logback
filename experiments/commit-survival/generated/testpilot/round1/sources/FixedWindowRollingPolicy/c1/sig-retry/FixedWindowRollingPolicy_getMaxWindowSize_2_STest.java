package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link FixedWindowRollingPolicy#getMaxWindowSize()}.
 * The method is protected, therefore we expose it via a subclass.
 */
public class FixedWindowRollingPolicy_getMaxWindowSize_2_STest {

    /**
     * Subclass that makes {@code getMaxWindowSize()} public for testing.
     */
    private static class TestableFixedWindowRollingPolicy extends FixedWindowRollingPolicy {
        public int exposeGetMaxWindowSize() {
            return super.getMaxWindowSize();
        }
    }

    @Test
    public void testGetMaxWindowSize() {
        // Arrange: create a policy, give it a mock context and a simple pattern containing %i
        TestableFixedWindowRollingPolicy policy = new TestableFixedWindowRollingPolicy();

        // Mock Context (no special behaviour needed)
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // Mock parent FileAppender – FixedWindowRollingPolicy expects a non‑null parent
        // and calls parent.isPrudent() during start().
        FileAppender<?> mockAppender = Mockito.mock(FileAppender.class);
        Mockito.when(mockAppender.isPrudent()).thenReturn(false);
        policy.setParent(mockAppender);

        // Use a pattern that contains the %i token (default IntegerTokenConverter max = 9999)
        policy.setFileNamePattern("log.%i.txt");

        // Act: start the policy (initialises the FileNamePattern) and query the max window size
        policy.start();
        int maxWindowSize = policy.exposeGetMaxWindowSize();

        // Assert: the default max window size for %i is 9999 (as defined in IntegerTokenConverter)
        assertEquals("Default max window size for %i should be 9999", 9999, maxWindowSize);
    }
}
