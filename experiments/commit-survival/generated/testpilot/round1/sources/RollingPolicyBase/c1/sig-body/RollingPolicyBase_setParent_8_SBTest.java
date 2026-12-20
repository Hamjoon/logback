package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#setParent(FileAppender)}.
 */
public class RollingPolicyBase_setParent_8_SBTest {

    /**
     * A minimal concrete implementation of {@link RollingPolicyBase}
     * exposing the protected {@code parent} field via a getter.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {
        @Override
        public void rollover() {
            // no‑op for testing
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        public FileAppender<?> getParent() {
            return this.parent;
        }
    }

    @Test
    public void testSetParent() {
        // Arrange: create a mock FileAppender and the test RollingPolicy instance
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = (FileAppender<Object>) Mockito.mock(FileAppender.class);
        TestRollingPolicy policy = new TestRollingPolicy();

        // Pre‑condition: parent should be null before setParent is called
        assertThat("Parent should initially be null", policy.getParent(), Matchers.nullValue());

        // Act: set the parent
        policy.setParent(mockAppender);

        // Assert: the internal parent field now references the mock appender
        assertThat("Parent should be set to the provided appender",
                policy.getParent(), Matchers.sameInstance(mockAppender));

        // Act: set the parent to null to ensure the method can clear the reference
        policy.setParent(null);

        // Assert: parent should be cleared
        assertThat("Parent should be null after setting null", policy.getParent(), Matchers.nullValue());
    }
}
