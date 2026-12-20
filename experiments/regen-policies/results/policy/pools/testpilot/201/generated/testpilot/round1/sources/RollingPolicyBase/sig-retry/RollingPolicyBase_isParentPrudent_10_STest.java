package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class RollingPolicyBase_isParentPrudent_10_STest {

    @Test
    public void testIsParentPrudent() throws Exception {
        // Create a RollingPolicyBase mock that calls real methods
        RollingPolicyBase rollingPolicy = Mockito.mock(RollingPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // Mock a FileAppender
        FileAppender appender = Mockito.mock(FileAppender.class);

        // ---- Scenario 1: parent is set and isPrudent() returns true ----
        Mockito.when(appender.isPrudent()).thenReturn(true);
        setParent(rollingPolicy, appender);
        assertTrue("When parent is prudent, isParentPrudent() should return true",
                rollingPolicy.isParentPrudent());

        // ---- Scenario 2: parent is set but isPrudent() returns false ----
        Mockito.when(appender.isPrudent()).thenReturn(false);
        // parent reference is already set, just change the stubbed return value
        assertFalse("When parent is not prudent, isParentPrudent() should return false",
                rollingPolicy.isParentPrudent());

        // ---- Scenario 3: parent is null ----
        setParent(rollingPolicy, null);
        assertFalse("When parent is null, isParentPrudent() should return false",
                rollingPolicy.isParentPrudent());
    }

    /**
     * Uses reflection to set the protected {@code parent} field of {@link RollingPolicyBase}.
     */
    private static void setParent(RollingPolicyBase rollingPolicy, FileAppender parent) throws Exception {
        Field parentField = RollingPolicyBase.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        parentField.set(rollingPolicy, parent);
    }
}
