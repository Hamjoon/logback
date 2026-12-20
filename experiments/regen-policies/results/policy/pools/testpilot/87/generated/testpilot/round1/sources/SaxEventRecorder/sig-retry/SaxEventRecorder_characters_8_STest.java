package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_characters_8_STest {

    @Test
    public void testCharacters() throws Exception {
        // Arrange – create a recorder with a dummy ContextAware
        Context dummyContext = Mockito.mock(Context.class);
        // ContextAwareImpl requires a Context and an Object (usually the owning class)
        ContextAwareImpl dummyAware = new ContextAwareImpl(dummyContext, "test");
        SaxEventRecorder recorder = new SaxEventRecorder(dummyAware);

        // -----------------------------------------------------------------
        // Use reflection to obtain the (private) event list that SaxEventRecorder
        // maintains.  This works even if the public API of SaxEventRecorder does
        // not expose a getEventList() method.
        // -----------------------------------------------------------------
        Field eventListField = SaxEventRecorder.class.getDeclaredField("eventList");
        eventListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> eventList = (List<Object>) eventListField.get(recorder);

        // pre‑condition: no events recorded yet
        assertThat(eventList, is(empty()));

        // Act – feed a character array slice
        char[] source = "HelloWorld".toCharArray(); // "HelloWorld"
        int start = 5; // points to the 'W' of "World"
        int length = 5; // "World"
        recorder.characters(source, start, length);

        // -----------------------------------------------------------------
        // After the call the private list should contain exactly one event.
        // -----------------------------------------------------------------
        assertThat(eventList, hasSize(1));

        Object event = eventList.get(0);
        // The concrete class is package‑private; we verify its name instead of
        // using a direct instanceof check (which would fail if the class is not
        // public).
        assertEquals("CharactersEvent", event.getClass().getSimpleName());

        // Use reflection to inspect the private fields of the inner class
        Class<?> clazz = event.getClass();

        Field chField = clazz.getDeclaredField("ch");
        chField.setAccessible(true);
        char[] recordedChars = (char[]) chField.get(event);

        Field startField = clazz.getDeclaredField("start");
        startField.setAccessible(true);
        int recordedStart = startField.getInt(event);

        Field lengthField = clazz.getDeclaredField("length");
        lengthField.setAccessible(true);
        int recordedLength = lengthField.getInt(event);

        // The stored slice should match the original slice
        assertArrayEquals(source, recordedChars);
        assertEquals(start, recordedStart);
        assertEquals(length, recordedLength);
        assertEquals("World", new String(recordedChars, recordedStart, recordedLength));
    }
}
