package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SaxEventInterpreter#getEventPlayer()}.
 *
 * The test verifies that:
 * <ul>
 *   <li>The returned {@code EventPlayer} instance is never {@code null}.</li>
 *   <li>Repeated calls return the exact same instance (i.e. the method is idempotent).</li>
 *   <li>The instance is of the expected inner‑class type {@code SaxEventInterpreter.EventPlayer}.</li>
 * </ul>
 */
public class SaxEventInterpreter_getEventPlayer_1_SBTest {

    @Test
    public void testGetEventPlayer() {
        // Arrange: create a mock Context (the interpreter only needs a Context reference)
        Context mockContext = Mockito.mock(Context.class);

        // Act: instantiate the interpreter and retrieve the EventPlayer twice
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext);
        SaxEventInterpreter.EventPlayer firstCall = interpreter.getEventPlayer();
        SaxEventInterpreter.EventPlayer secondCall = interpreter.getEventPlayer();

        // Assert: the returned object is not null
        assertNotNull("EventPlayer should not be null", firstCall);

        // Assert: both calls return the same instance
        assertSame("Subsequent calls must return the same EventPlayer instance", firstCall, secondCall);

        // Assert: the instance is of the correct inner‑class type
        assertTrue("Returned object must be an instance of SaxEventInterpreter.EventPlayer",
                firstCall instanceof SaxEventInterpreter.EventPlayer);
    }
}
