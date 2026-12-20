package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getEventPlayer_1_SBTest {

    @Test
    public void testGetEventPlayer() {
        // Arrange: create the required mocks and an empty event list
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEventList = Collections.emptyList();

        // SaxEventInterpreter has a constructor that needs all four arguments
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                mockContext, mockRuleStore, mockElementPath, emptyEventList);

        // Act: obtain the EventPlayer
        Object eventPlayer = interpreter.getEventPlayer();

        // Assert: the returned object is not null
        assertNotNull("EventPlayer should not be null", eventPlayer);

        // Assert: the returned object is an inner class named EventPlayer of SaxEventInterpreter
        Class<?> epClass = eventPlayer.getClass();
        assertEquals("Inner class should be named EventPlayer",
                "EventPlayer", epClass.getSimpleName());
        assertEquals("EventPlayer must be declared inside SaxEventInterpreter",
                SaxEventInterpreter.class, epClass.getEnclosingClass());

        // Assert: subsequent calls return the same instance (singleton per interpreter)
        assertSame("Repeated calls must return the same EventPlayer instance",
                eventPlayer, interpreter.getEventPlayer());

        // Assert: the EventPlayer holds a reference back to its SaxEventInterpreter
        try {
            java.lang.reflect.Field interpreterField =
                    epClass.getDeclaredField("interpreter");
            interpreterField.setAccessible(true);
            Object backReference = interpreterField.get(eventPlayer);
            assertSame("EventPlayer must reference the originating SaxEventInterpreter",
                    interpreter, backReference);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access the 'interpreter' field of EventPlayer: " + e);
        }
    }
}
