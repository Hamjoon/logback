package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.PrintStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#setRetrospective(long)}.
 */
public class OnPrintStreamStatusListenerBase_setRetrospective_5_SBTest {

    @Test
    public void testSetRetrospective() throws Exception {
        // Create a concrete instance of the abstract base class via an anonymous subclass
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            public PrintStream getPrintStream() {
                // Use a harmless PrintStream for the test
                return System.out;
            }
        };

        // Set a non‑zero retrospective value and verify the private field is updated
        long firstValue = 12345L;
        listener.setRetrospective(firstValue);
        Field retrospectiveField = OnPrintStreamStatusListenerBase.class
                .getDeclaredField("retrospectiveThreshold");
        retrospectiveField.setAccessible(true);
        long storedFirst = (Long) retrospectiveField.get(listener);
        assertEquals("Retrospective value should be set to the first value", firstValue, storedFirst);

        // Set the retrospective value to zero and verify the change
        long secondValue = 0L;
        listener.setRetrospective(secondValue);
        long storedSecond = (Long) retrospectiveField.get(listener);
        assertEquals("Retrospective value should be updated to zero", secondValue, storedSecond);
    }
}
