package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getLevel_5_SBTest {

    @Test
    public void testGetLevel() {
        // Create a StatusBase instance using the no‑arg constructor.
        StatusBase status = new StatusBase();

        // By default the level should be 0 (INFO). Verify this expectation.
        assertEquals("Default level should be INFO (0)", 0, status.getLevel());

        // Change the level to WARN (1) and verify.
        status.setLevel(1);
        assertEquals("Level after setLevel(1) should be 1 (WARN)", 1, status.getLevel());

        // Change the level to ERROR (2) and verify.
        status.setLevel(2);
        assertEquals("Level after setLevel(2) should be 2 (ERROR)", 2, status.getLevel());
    }
}
