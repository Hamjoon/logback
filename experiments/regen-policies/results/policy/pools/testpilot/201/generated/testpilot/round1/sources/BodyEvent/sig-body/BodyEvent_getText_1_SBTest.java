package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

public class BodyEvent_getText_1_SBTest {

    @Test
    public void testGetText() throws Exception {
        // Obtain a no‑arg constructor (it may be non‑public) and create an instance.
        Constructor<BodyEvent> ctor = BodyEvent.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        BodyEvent event = ctor.newInstance();

        // Access the private 'text' field.
        Field textField = BodyEvent.class.getDeclaredField("text");
        textField.setAccessible(true);

        // 1. Non‑null text should be trimmed.
        textField.set(event, "   hello world   ");
        assertEquals("hello world", event.getText());

        // 2. Null text should be returned as null (no NPE).
        textField.set(event, null);
        assertNull(event.getText());

        // 3. Text without surrounding whitespace should be returned unchanged.
        textField.set(event, "alreadyTrimmed");
        assertEquals("alreadyTrimmed", event.getText());
    }
}
