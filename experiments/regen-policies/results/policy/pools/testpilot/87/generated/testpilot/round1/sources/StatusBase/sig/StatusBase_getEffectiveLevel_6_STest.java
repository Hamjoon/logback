package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getEffectiveLevel_6_STest {

    @Test
    public void testGetEffectiveLevel() {
        // Create a concrete instance of the abstract StatusBase
        StatusBase status = new StatusBase() {
            @Override
            public String getMessage() {
                return "dummy message";
            }
        };

        // 1) When effectiveLevel is not set, getEffectiveLevel should return the current level
        status.setLevel(Status.WARN);               // WARN = 1
        assertEquals("Effective level should equal the set level when not overridden",
                Status.WARN, status.getEffectiveLevel());

        // 2) After explicitly setting an effective level, getEffectiveLevel must return that value
        status.setEffectiveLevel(Status.ERROR);     // ERROR = 2
        assertEquals("Effective level should reflect the explicitly set effective level",
                Status.ERROR, status.getEffectiveLevel());

        // 3) Changing the underlying level should no longer affect the effective level
        status.setLevel(Status.INFO);               // INFO = 0
        assertEquals("Effective level should remain the overridden value even after base level changes",
                Status.ERROR, status.getEffectiveLevel());
    }
}
