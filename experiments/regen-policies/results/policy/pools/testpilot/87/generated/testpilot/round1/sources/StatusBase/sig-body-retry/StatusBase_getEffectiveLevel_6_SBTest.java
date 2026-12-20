package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StatusBase#getEffectiveLevel()}.
 */
public class StatusBase_getEffectiveLevel_6_SBTest {

    @Test
    public void testGetEffectiveLevel() {
        // Base status with level 20 (INFO)
        StatusBase base = new StatusBase(20, "base", null) {
            @Override public String getMessage() { return "base"; }
            @Override public Throwable getThrowable() { return null; }
        };

        // Child status with a lower effective level (10)
        Status low = Mockito.mock(Status.class);
        Mockito.when(low.getEffectiveLevel()).thenReturn(10);

        // Child status with a higher effective level (30)
        Status high = Mockito.mock(Status.class);
        Mockito.when(high.getEffectiveLevel()).thenReturn(30);

        // Add children to the base status
        base.add(low);
        base.add(high);

        // The effective level should be the maximum of base (20), low (10) and high (30) => 30
        assertEquals(30, base.getEffectiveLevel());

        // Verify that a StatusBase without children returns its own level
        StatusBase solo = new StatusBase(15, "solo", null) {
            @Override public String getMessage() { return "solo"; }
            @Override public Throwable getThrowable() { return null; }
        };
        assertEquals(15, solo.getEffectiveLevel());
    }
}
