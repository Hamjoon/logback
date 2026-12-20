package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getOrigin_8_STest {

    @Test
    public void testGetOrigin() {
        // Create a StatusBase instance
        StatusBase status = new StatusBase();

        // By default the origin should be null
        assertNull("Origin should be null before it is set", status.getOrigin());

        // Set a non‑null origin and verify it is returned unchanged
        Object firstOrigin = new Object();
        status.setOrigin(firstOrigin);
        assertSame("Origin should be the same object that was set", firstOrigin, status.getOrigin());

        // Change the origin to a different value and verify the update
        String secondOrigin = "newOrigin";
        status.setOrigin(secondOrigin);
        assertEquals("Origin should reflect the most recent value set", secondOrigin, status.getOrigin());
    }
}
