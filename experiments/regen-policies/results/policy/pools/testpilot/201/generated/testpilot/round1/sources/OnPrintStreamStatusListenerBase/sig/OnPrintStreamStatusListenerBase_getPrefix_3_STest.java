package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_getPrefix_3_STest {

    @Test
    public void testGetPrefix() {
        // instantiate the listener (it is a concrete class)
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase();

        // 1. The default prefix should be non‑null (the exact default value is not part of the contract)
        String defaultPrefix = listener.getPrefix();
        assertNotNull("Default prefix must not be null", defaultPrefix);

        // 2. After setting a custom prefix, getPrefix must return the exact value that was set
        String customPrefix = "MyCustomPrefix";
        listener.setPrefix(customPrefix);
        assertEquals("getPrefix should return the value set via setPrefix", customPrefix, listener.getPrefix());
    }
}
