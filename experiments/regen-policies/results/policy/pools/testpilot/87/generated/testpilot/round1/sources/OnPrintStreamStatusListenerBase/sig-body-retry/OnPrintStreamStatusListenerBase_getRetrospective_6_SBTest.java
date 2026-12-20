package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.io.PrintStream;
import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link OnPrintStreamStatusListenerBase#getRetrospective()} method.
 */
public class OnPrintStreamStatusListenerBase_getRetrospective_6_SBTest {

    @Test
    public void testGetRetrospective() throws Exception {
        // Create a minimal concrete instance of the abstract base class.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
            @Override public PrintStream getPrintStream() { return null; }
            @Override public void addStatusEvent(Status status) {}
        };

        // The field name in the actual Logback source is "retrospectiveThreshold".
        // The comment in the prompt contains a typo ("retrospectiveThresold").
        // We try both names to be robust against either spelling.
        String[] possibleFieldNames = {"retrospectiveThreshold", "retrospectiveThresold"};
        Field field = null;
        for (String name : possibleFieldNames) {
            try {
                field = OnPrintStreamStatusListenerBase.class.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException ignored) { }
        }
        if (field == null) {
            throw new IllegalStateException("Unable to locate retrospective threshold field");
        }
        field.setAccessible(true);

        long expected = 12345L;
        field.setLong(listener, expected);

        // Verify that the getter returns the value we set via reflection.
        assertEquals("The getter should return the value stored in the retrospective field",
                expected, listener.getRetrospective());
    }
}
