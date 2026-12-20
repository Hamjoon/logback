package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class FixedDelay_nextDelay_1_SDTest {

    @Test
    public void testNextDelay() {
        // Arrange: create a FixedDelay instance with an initial delay
        long initialDelay = 1234L;
        FixedDelay fixedDelay = new FixedDelay((int) initialDelay);

        // Act & Assert: nextDelay should consistently return the initially set value
        for (int i = 0; i < 5; i++) {
            assertEquals("nextDelay should return the initially configured delay",
                         initialDelay, fixedDelay.nextDelay());
        }

        // Arrange: create another FixedDelay instance with a different delay
        long newDelay = 5678L;
        FixedDelay fixedDelay2 = new FixedDelay((int) newDelay);

        // Act & Assert: nextDelay should now return the updated value
        for (int i = 0; i < 5; i++) {
            assertEquals("nextDelay should reflect the updated delay",
                         newDelay, fixedDelay2.nextDelay());
        }
    }
}
