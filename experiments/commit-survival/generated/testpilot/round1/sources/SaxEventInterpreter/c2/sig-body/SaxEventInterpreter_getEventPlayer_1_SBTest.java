package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Test for {@link SaxEventInterpreter#getEventPlayer()}.
 * The test injects a mock {@code EventPlayer} into the private field
 * and verifies that the getter returns exactly that instance.
 */
public class SaxEventInterpreter_getEventPlayer_1_SBTest {

    @Test
    public void testGetEventPlayer() throws Exception {
        // Create an interpreter instance (default constructor is sufficient for the test)
        SaxEventInterpreter interpreter = new SaxEventInterpreter();

        // Create a mock EventPlayer (inner class of SaxEventInterpreter)
        SaxEventInterpreter.EventPlayer mockPlayer = Mockito.mock(SaxEventInterpreter.EventPlayer.class);

        // Use reflection to replace the private 'eventPlayer' field with the mock
        Field eventPlayerField = SaxEventInterpreter.class.getDeclaredField("eventPlayer");
        eventPlayerField.setAccessible(true);
        eventPlayerField.set(interpreter, mockPlayer);

        // Verify that the getter returns the same instance that was injected
        assertSame(
                "SaxEventInterpreter#getEventPlayer() should return the injected EventPlayer instance",
                mockPlayer,
                interpreter.getEventPlayer()
        );
    }
}
