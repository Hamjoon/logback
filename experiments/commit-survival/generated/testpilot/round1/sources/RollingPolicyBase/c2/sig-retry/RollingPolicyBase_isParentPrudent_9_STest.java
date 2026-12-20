package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#isParentPrudent()}.
 */
public class RollingPolicyBase_isParentPrudent_9_STest {

    /**
     * Verifies that {@code isParentPrudent()} returns {@code false} when no parent is set,
     * returns {@code true} when the parent {@link FileAppender} reports {@code true} for
     * {@code isPrudent()}, and returns {@code false} when the parent reports {@code false}.
     */
    @Test
    public void testIsParentPrudent() {
        // --------------------------------------------------------------------
        // Helper concrete class – RollingPolicyBase is abstract, we only need
        // to implement the abstract methods for instantiation.
        // --------------------------------------------------------------------
        class ConcreteRollingPolicy extends RollingPolicyBase {
            @Override
            public void rollover() {
                // No‑op for this test.
            }

            @Override
            public String getActiveFileName() {
                // Not used in this test; returning null is sufficient.
                return null;
            }
        }

        ConcreteRollingPolicy policy = new ConcreteRollingPolicy();

        // 1. No parent set → should be false.
        assertFalse("When parent is null, isParentPrudent() must return false.", policy.isParentPrudent());

        // 2. Parent set to a prudent appender → should be true.
        @SuppressWarnings("unchecked")
        FileAppender<Object> prudentAppender = Mockito.mock(FileAppender.class);
        Mockito.when(prudentAppender.isPrudent()).thenReturn(true);
        policy.setParent(prudentAppender);
        assertTrue("When parent is prudent, isParentPrudent() must return true.", policy.isParentPrudent());

        // 3. Parent set to a non‑prudent appender → should be false.
        @SuppressWarnings("unchecked")
        FileAppender<Object> nonPrudentAppender = Mockito.mock(FileAppender.class);
        Mockito.when(nonPrudentAppender.isPrudent()).thenReturn(false);
        policy.setParent(nonPrudentAppender);
        assertFalse("When parent is not prudent, isParentPrudent() must return false.", policy.isParentPrudent());
    }
}
