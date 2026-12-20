package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_putProperty_4_SBTest {

    private static final String HOSTNAME_KEY = "HOSTNAME";

    @Test
    public void testPutProperty() {
        ContextBase context = new ContextBase();

        // ----- regular property handling -----
        String regularKey = "myKey";
        String regularVal = "myValue";
        context.putProperty(regularKey, regularVal);
        assertEquals("Regular property should be stored unchanged",
                regularVal, context.getProperty(regularKey));

        // ----- HOSTNAME key handling (exact case) -----
        String hostnameVal = "myHost";
        context.putProperty(HOSTNAME_KEY, hostnameVal);
        assertEquals("HOSTNAME property should be stored via putHostnameProperty",
                hostnameVal, context.getProperty(HOSTNAME_KEY));

        // ----- HOSTNAME key handling (different case) -----
        String hostnameValLower = "lowerHost";
        context.putProperty("hostname", hostnameValLower); // case‑insensitive match
        assertEquals("HOSTNAME property should be stored even when key case differs",
                hostnameValLower, context.getProperty(HOSTNAME_KEY));
    }
}
