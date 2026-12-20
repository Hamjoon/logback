package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#setParent(FileAppender)}.
 */
public class RollingPolicyBase_setParent_8_STest {

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase} exposing the
     * protected {@code parent} field and the {@code getContext()} method for
     * verification.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {
        // expose parent for assertions
        FileAppender<?> getParent() {
            return this.parent;
        }

        // trivial implementations of abstract methods
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public void rollover() {
            // no‑op
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        @Override
        public boolean isStarted() {
            return false;
        }
    }

    @Test
    public void testSetParent() {
        // Arrange: create a mock appender and a mock context
        Context mockContext = Mockito.mock(Context.class);
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);
        Mockito.when(mockAppender.getContext()).thenReturn(mockContext);

        TestRollingPolicy policy = new TestRollingPolicy();

        // Act: set the parent appender
        policy.setParent(mockAppender);

        // Assert: the parent field is set correctly
        assertSame("Parent appender should be stored", mockAppender, policy.getParent());

        // Assert: the policy's context should be the same as the appender's context
        assertSame("Context should be propagated from appender", mockContext, policy.getContext());

        // Act: set parent to null to verify cleanup behaviour
        policy.setParent(null);

        // Assert: parent should be cleared
        assertNull("Parent should be cleared when null is passed", policy.getParent());

        // Assert: context should be cleared (set to null) when parent is null
        assertNull("Context should be cleared when parent is null", policy.getContext());
    }
}
