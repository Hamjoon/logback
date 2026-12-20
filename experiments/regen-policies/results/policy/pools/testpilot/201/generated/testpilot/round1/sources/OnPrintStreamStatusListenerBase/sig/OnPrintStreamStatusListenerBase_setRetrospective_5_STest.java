package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#setRetrospective(long)}.
 */
public class OnPrintStreamStatusListenerBase_setRetrospective_5_STest {

    @Test
    public void testSetRetrospective() throws Exception {
        // Create a concrete instance (the class is not abstract in the current Logback version,
        // but using an anonymous subclass works in either case).
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {};

        // Verify the default value (should be 0 as per Logback source).
        Field retrospectiveField = OnPrintStreamStatusListenerBase.class.getDeclaredField("retrospective");
        retrospectiveField.setAccessible(true);
        long defaultValue = (Long) retrospectiveField.get(listener);
        assertEquals("Default retrospective should be 0", 0L, defaultValue);

        // Set a specific retrospective value.
        long expected = 12345L;
        listener.setRetrospective(expected);

        // Retrieve the private field via reflection and assert it was updated.
        long actual = (Long) retrospectiveField.get(listener);
        assertEquals("Retrospective field should be updated by setRetrospective()", expected, actual);
    }
}
