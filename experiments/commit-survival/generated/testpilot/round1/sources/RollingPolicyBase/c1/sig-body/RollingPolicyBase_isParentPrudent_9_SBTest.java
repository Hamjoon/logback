package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#isParentPrudent()}.
 */
public class RollingPolicyBase_isParentPrudent_9_SBTest {

    @Test
    public void testIsParentPrudent() {
        // Mock a FileAppender and control its isPrudent() return value.
        @SuppressWarnings("unchecked")
        FileAppender<Object> mockAppender = Mockito.mock(FileAppender.class);
        Mockito.when(mockAppender.isPrudent()).thenReturn(true);

        // Create a minimal concrete RollingPolicyBase implementation.
        RollingPolicyBase<Object> rollingPolicy = new RollingPolicyBase<Object>() {
            @Override
            public void rollover() {
                // no‑op for this test
            }

            @Override
            public boolean isTriggeringEvent(FileAppender<Object> appender, Object eventObject) {
                // no‑op for this test
                return false;
            }
        };

        // Attach the mocked parent.
        rollingPolicy.setParent(mockAppender);

        // Verify that isParentPrudent() reflects the parent's prudent flag.
        assertTrue("When parent.isPrudent() returns true, isParentPrudent() should be true",
                rollingPolicy.isParentPrudent());

        // Change the mock's behaviour and verify the opposite case.
        Mockito.when(mockAppender.isPrudent()).thenReturn(false);
        assertFalse("When parent.isPrudent() returns false, isParentPrudent() should be false",
                rollingPolicy.isParentPrudent());
    }
}
