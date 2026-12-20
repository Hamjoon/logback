package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#setResetResistant(boolean)}.
 */
public class OnPrintStreamStatusListenerBase_setResetResistant_10_STest {

    @Test
    public void testSetResetResistant() throws Exception {
        // Create a real‑method mock of the abstract class so that the actual
        // implementation of setResetResistant(boolean) is exercised.
        OnPrintStreamStatusListenerBase listener =
                Mockito.mock(OnPrintStreamStatusListenerBase.class, Mockito.CALLS_REAL_METHODS);

        // Access the private field that stores the flag.
        Field resetResistantField = OnPrintStreamStatusListenerBase.class
                .getDeclaredField("resetResistant");
        resetResistantField.setAccessible(true);

        // The default value should be false.
        assertFalse("Default resetResistant should be false",
                (Boolean) resetResistantField.get(listener));

        // Set to true and verify.
        listener.setResetResistant(true);
        assertTrue("resetResistant should be true after setting true",
                (Boolean) resetResistantField.get(listener));

        // Set back to false and verify.
        listener.setResetResistant(false);
        assertFalse("resetResistant should be false after setting false",
                (Boolean) resetResistantField.get(listener));
    }
}
