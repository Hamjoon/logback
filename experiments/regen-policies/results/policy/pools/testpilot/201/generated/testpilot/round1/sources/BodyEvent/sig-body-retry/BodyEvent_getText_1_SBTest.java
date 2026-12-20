package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link BodyEvent#getText()}.
 *
 * <p>The original test failed because {@code BodyEvent} does not provide a
 * no‑argument constructor.  In the current Logback version the only
 * constructor is {@code BodyEvent(String text)}.  This test obtains that
 * constructor via reflection, creates an instance, and then manipulates the
 * private {@code text} field directly to verify the trimming behaviour of
 * {@code getText()}.</p>
 */
public class BodyEvent_getText_1_SBTest {

    @Test
    public void testGetText() throws Exception {
        // Obtain the (String) constructor – it may be non‑public.
        Constructor<BodyEvent> ctor = BodyEvent.class.getDeclaredConstructor(String.class);
        ctor.setAccessible(true);
        // Create an instance with any initial value; it will be overwritten later.
        BodyEvent event = ctor.newInstance("");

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
