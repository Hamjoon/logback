package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertSame;

/**
 * Test for {@link SaxEventInterpreter#getEventPlayer()}.
 * The test injects a mock {@code EventPlayer} into the private field
 * and verifies that the getter returns exactly that instance.
 */
public class SaxEventInterpreter_getEventPlayer_1_SBTest {

    @Test
    public void testGetEventPlayer() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create the interpreter instance.
        // -----------------------------------------------------------------
        // All constructor arguments can be simple mocks or empty collections.
        Context mockContext = Mockito.mock(Context.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        ElementPath mockElementPath = Mockito.mock(ElementPath.class);
        List<SaxEvent> emptyEvents = new ArrayList<>();

        SaxEventInterpreter interpreter =
                new SaxEventInterpreter(mockContext, mockRuleStore, mockElementPath, emptyEvents);

        // -----------------------------------------------------------------
        // 2. Create a mock of the *private* inner class EventPlayer.
        // -----------------------------------------------------------------
        // The inner class is not visible to the test code, so we obtain it
        // via reflection and let Mockito create a mock for that Class object.
        Class<?> eventPlayerClass = Class.forName(
                "ch.qos.logback.core.joran.spi.SaxEventInterpreter$EventPlayer");
        Object mockPlayer = Mockito.mock(eventPlayerClass);

        // -----------------------------------------------------------------
        // 3. Replace the private 'eventPlayer' field with the mock.
        // -----------------------------------------------------------------
        Field eventPlayerField = SaxEventInterpreter.class.getDeclaredField("eventPlayer");
        eventPlayerField.setAccessible(true);
        eventPlayerField.set(interpreter, mockPlayer);

        // -----------------------------------------------------------------
        // 4. Invoke the getter (also via reflection) and verify the result.
        // -----------------------------------------------------------------
        Method getEventPlayerMethod = SaxEventInterpreter.class
                .getDeclaredMethod("getEventPlayer");
        getEventPlayerMethod.setAccessible(true);
        Object returnedPlayer = getEventPlayerMethod.invoke(interpreter);

        assertSame(
                "SaxEventInterpreter#getEventPlayer() should return the injected EventPlayer instance",
                mockPlayer,
                returnedPlayer
        );
    }
}
