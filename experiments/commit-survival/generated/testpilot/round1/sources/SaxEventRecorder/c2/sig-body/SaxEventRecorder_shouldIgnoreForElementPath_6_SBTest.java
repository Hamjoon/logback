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

        boolean shouldIgnore(String tagName) {
            return super.shouldIgnoreForElementPath(tagName);
        }
    }

    @Test
    public void testShouldIgnoreForElementPath() {
        // Arrange: a mock Context is sufficient – SaxEventRecorder does not use it
        // for the logic under test.
        Context mockContext = Mockito.mock(Context.class);
        TestRecorder recorder = new TestRecorder(mockContext);

        // Act & Assert: known ignored element names.
        assertTrue("The tag 'configuration' should be ignored", recorder.shouldIgnore("configuration"));
        assertTrue("The tag 'included' should be ignored", recorder.shouldIgnore("included"));

        // Act & Assert: other element names must not be ignored.
        assertFalse("The tag 'appender' should NOT be ignored", recorder.shouldIgnore("appender"));
        assertFalse("An empty tag name should NOT be ignored", recorder.shouldIgnore(""));
        assertFalse("A random tag name should NOT be ignored", recorder.shouldIgnore("randomTag"));
    }
}
