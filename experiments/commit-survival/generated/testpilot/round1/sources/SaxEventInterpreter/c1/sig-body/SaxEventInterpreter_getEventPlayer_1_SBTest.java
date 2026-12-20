package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getEventPlayer_1_SBTest {

    @Test
    public void testGetEventPlayer() {
        // Arrange: create a mock Context and a SaxEventInterpreter instance
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter interpreter = new SaxEventInterpreter(mockContext);

        // Act: obtain the EventPlayer
        Object eventPlayer = interpreter.getEventPlayer();

        // Assert: the returned object is not null
        assertNotNull("EventPlayer should not be null", eventPlayer);

        // Assert: the returned object is of the expected inner type
        assertTrue("EventPlayer should be an instance of SaxEventInterpreter.EventPlayer",
                eventPlayer instanceof SaxEventInterpreter.EventPlayer);

        // Assert: subsequent calls return the same instance (singleton per interpreter)
        assertSame("Repeated calls must return the same EventPlayer instance",
                eventPlayer, interpreter.getEventPlayer());

        // Assert: the EventPlayer holds a reference back to its SaxEventInterpreter
        try {
            java.lang.reflect.Field interpreterField =
                    eventPlayer.getClass().getDeclaredField("interpreter");
            interpreterField.setAccessible(true);
            Object backReference = interpreterField.get(eventPlayer);
            assertSame("EventPlayer must reference the originating SaxEventInterpreter",
                    interpreter, backReference);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access the 'interpreter' field of EventPlayer: " + e);
        }
    }
}
