package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class EventPlayer_getCopyOfPlayerEventList_1_SBDTest {

    /**
     * Minimal {@link SaxEvent} implementation used only to have distinct objects.
     */
    private static class DummyEvent extends SaxEvent {
        DummyEvent() {
            super((Locator) null);
        }

        @Override
        public void replay(SaxEventInterpreter interpreter) {
            // no‑op – we never replay in this test
        }
    }

    @Test
    public void testGetCopyOfPlayerEventList() throws Exception {
        // -----------------------------------------------------------------
        // Create a dummy interpreter – we do not need any real behaviour.
        // -----------------------------------------------------------------
        SaxEventInterpreter dummyInterpreter = (SaxEventInterpreter) Proxy.newProxyInstance(
                SaxEventInterpreter.class.getClassLoader(),
                new Class[]{SaxEventInterpreter.class},
                (proxy, method, args) -> {
                    // All methods are no‑ops; return null or default primitive values.
                    Class<?> returnType = method.getReturnType();
                    if (returnType.isPrimitive()) {
                        if (returnType == boolean.class) return false;
                        if (returnType == char.class) return '\0';
                        if (returnType == byte.class) return (byte) 0;
                        if (returnType == short.class) return (short) 0;
                        if (returnType == int.class) return 0;
                        if (returnType == long.class) return 0L;
                        if (returnType == float.class) return 0f;
                        if (returnType == double.class) return 0d;
                    }
                    return null;
                });

        // -----------------------------------------------------------------
        // Initialise the EventPlayer with the dummy interpreter and an empty list.
        // -----------------------------------------------------------------
        EventPlayer player = new EventPlayer(dummyInterpreter, new ArrayList<>());

        // -----------------------------------------------------------------
        // Create three distinct SaxEvent instances (using the dummy subclass).
        // -----------------------------------------------------------------
        SaxEvent start = new DummyEvent();
        SaxEvent body  = new DummyEvent();
        SaxEvent end   = new DummyEvent();

        // -----------------------------------------------------------------
        // Access the internal list via reflection (the field is package‑private).
        // -----------------------------------------------------------------
        Field saxEventsField = EventPlayer.class.getDeclaredField("saxEvents");
        saxEventsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> internalList = (List<SaxEvent>) saxEventsField.get(player);

        // Populate the internal list
        internalList.add(start);
        internalList.add(body);
        internalList.add(end);

        // -----------------------------------------------------------------
        // Obtain a copy from the method under test
        // -----------------------------------------------------------------
        List<SaxEvent> copy = player.getCopyOfPlayerEventList();

        // Verify that the copy contains the same elements in the same order
        assertEquals("Copy should contain three events", 3, copy.size());
        assertSame("First element should be the same instance as added", start, copy.get(0));
        assertSame("Second element should be the same instance as added", body, copy.get(1));
        assertSame("Third element should be the same instance as added", end, copy.get(2));

        // Verify that the returned list is a new object (modifying it must not affect the player)
        assertNotSame("Returned list must be a new list, not the internal one",
                copy, player.getCopyOfPlayerEventList());

        // Mutate the copy and ensure the player's internal list stays unchanged
        copy.remove(0);
        List<SaxEvent> afterMutation = player.getCopyOfPlayerEventList();
        assertEquals("Player's internal list should still have three elements after copy mutation",
                3, afterMutation.size());
        assertSame("First element after mutation should still be the original start event",
                start, afterMutation.get(0));
    }
}
