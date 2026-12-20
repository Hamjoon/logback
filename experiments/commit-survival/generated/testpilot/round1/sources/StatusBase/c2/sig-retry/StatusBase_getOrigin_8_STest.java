package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getOrigin_8_STest {

    /**
     * Concrete implementation of the abstract {@link StatusBase} that
     * exposes a public method for setting the origin. The {@code getLevel()}
     * method is required by the abstract class and can return any int value
     * for the purpose of this test.
     */
    private static class ConcreteStatus extends StatusBase {
        ConcreteStatus() {
            super();
        }

        @Override
        public int getLevel() {
            // The actual level is irrelevant for the getOrigin test.
            return 0;
        }

        /** Public wrapper around the protected {@code setOrigin} method. */
        public void setOriginPublic(Object origin) {
            super.setOrigin(origin);
        }
    }

    @Test
    public void testGetOrigin() {
        // Create a concrete StatusBase instance
        ConcreteStatus status = new ConcreteStatus();

        // By default the origin should be null
        assertNull("Origin should be null before it is set", status.getOrigin());

        // Set a non‑null origin and verify it is returned unchanged
        Object firstOrigin = new Object();
        status.setOriginPublic(firstOrigin);
        assertSame("Origin should be the same object that was set", firstOrigin, status.getOrigin());

        // Change the origin to a different value and verify the update
        String secondOrigin = "newOrigin";
        status.setOriginPublic(secondOrigin);
        assertEquals("Origin should reflect the most recent value set", secondOrigin, status.getOrigin());
    }
}
