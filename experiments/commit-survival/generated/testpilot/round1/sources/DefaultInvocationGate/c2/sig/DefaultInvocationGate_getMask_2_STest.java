package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DefaultInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultInvocationGate_getMask_2_STest {

    @Test
    public void testGetMask() {
        final String PROP_NAME = "logback.invocationGateMask";
        String original = System.getProperty(PROP_NAME);
        try {
            // ---- scenario 1: property is set ----
            System.setProperty(PROP_NAME, "12345");
            DefaultInvocationGate gateWithProp = new DefaultInvocationGate();
            assertEquals("Mask should reflect the system property value", 12345L, gateWithProp.getMask());

            // ---- scenario 2: property is absent (default) ----
            System.clearProperty(PROP_NAME);
            DefaultInvocationGate gateDefault = new DefaultInvocationGate();
            assertEquals("Mask should be 0 when the system property is not defined", 0L, gateDefault.getMask());
        } finally {
            // restore original system property state
            if (original != null) {
                System.setProperty(PROP_NAME, original);
            } else {
                System.clearProperty(PROP_NAME);
            }
        }
    }
}
