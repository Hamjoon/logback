package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultInvocationGate_getInvocationCounter_3_STest {

    @Test
    public void testGetInvocationCounter() {
        // Arrange: create a fresh DefaultInvocationGate instance
        DefaultInvocationGate gate = new DefaultInvocationGate();

        // Act: retrieve the invocation counter immediately after construction
        long counter = gate.getInvocationCounter();

        // Assert: the counter should start at 0
        assertEquals("Invocation counter should be zero for a newly created gate", 0L, counter);
    }
}
