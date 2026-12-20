package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventRecorder#shouldIgnoreForElementPath(String)}.
 * The method is {@code protected}, therefore we expose it via a small
 * concrete subclass that delegates to the super implementation.
 */
public class SaxEventRecorder_shouldIgnoreForElementPath_6_SBTest {

    /**
     * Simple concrete subclass that makes the protected method accessible.
     */
    private static class TestRecorder extends SaxEventRecorder {
        TestRecorder(Context context) {
            super(context);
        }

        /**
         * Delegates to the protected {@code shouldIgnoreForElementPath} method.
         *
         * @param elementPath the element path to test
         * @return {@code true} if the element path should be ignored
         */
        boolean shouldIgnore(String elementPath) {
            return super.shouldIgnoreForElementPath(elementPath);
        }
    }

    @Test
    public void testShouldIgnoreForElementPath() {
        // Arrange: a mock Context is sufficient – SaxEventRecorder does not use it
        // for the logic under test.
        Context mockContext = Mockito.mock(Context.class);
        TestRecorder recorder = new TestRecorder(mockContext);

        // The implementation of {@code shouldIgnoreForElementPath} expects a
        // *full* element path (e.g. "/configuration", "/included") rather than
        // just the raw tag name.  Therefore we pass the paths with a leading
        // slash, which matches the behaviour of the real recorder.
        assertTrue("The element path '/configuration' should be ignored",
                recorder.shouldIgnore("/configuration"));
        assertTrue("The element path '/included' should be ignored",
                recorder.shouldIgnore("/included"));

        // Other element paths must not be ignored.
        assertFalse("The element path '/appender' should NOT be ignored",
                recorder.shouldIgnore("/appender"));
        assertFalse("An empty element path should NOT be ignored",
                recorder.shouldIgnore(""));
        assertFalse("A random element path should NOT be ignored",
                recorder.shouldIgnore("/randomTag"));
    }
}
