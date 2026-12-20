package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_characters_8_STest {

    @Test
    public void testCharacters() throws Exception {
        // Arrange – create a recorder with a dummy ContextAware
        Context dummyContext = org.mockito.Mockito.mock(Context.class);
        ContextAwareImpl dummyAware = new ContextAwareImpl(dummyContext);
        SaxEventRecorder recorder = new SaxEventRecorder(dummyAware);

        // pre‑condition: no events recorded yet
        assertThat(recorder.getEventList(), is(empty()));

        // Act – feed a character array slice
        char[] source = "HelloWorld".toCharArray(); // "HelloWorld"
        int start = 5; // points to the 'W' of "World"
        int length = 5; // "World"
        recorder.characters(source, start, length);

        // Assert – one event recorded and it is a CharactersEvent with correct data
        List<SaxEventRecorder.SaxEvent> events = recorder.getEventList();
        assertThat(events, hasSize(1));

        Object event = events.get(0);
        assertTrue(event instanceof SaxEventRecorder.CharactersEvent);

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
