package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#isParentPrudent()}.
 */
public class RollingPolicyBase_isParentPrudent_9_STest {

    @Test
    public void testIsParentPrudent() {
        // Create a minimal concrete instance of the abstract RollingPolicyBase
        RollingPolicyBase rollingPolicy = new RollingPolicyBase() {
            @Override public void start() {}
            @Override public void stop() {}
            @Override public void rollover() {}
            @Override public String getActiveFileName() { return null; }
        };

        // Scenario 1: parent appender is prudent
        @SuppressWarnings("unchecked")
        FileAppender<Object> prudentAppender = Mockito.mock(FileAppender.class);
        Mockito.when(prudentAppender.isPrudent()).thenReturn(true);
        rollingPolicy.setParent(prudentAppender);
        assertTrue("Expected isParentPrudent() to be true when parent is prudent", rollingPolicy.isParentPrudent());

        // Scenario 2: parent appender is not prudent
        @SuppressWarnings("unchecked")
        FileAppender<Object> nonPrudentAppender = Mockito.mock(FileAppender.class);
        Mockito.when(nonPrudentAppender.isPrudent()).thenReturn(false);
        rollingPolicy.setParent(nonPrudentAppender);
        assertFalse("Expected isParentPrudent() to be false when parent is not prudent", rollingPolicy.isParentPrudent());
    }
}
