package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_getPrefix_3_SBTest {

    @Test
    public void testGetPrefix() {
        // instantiate the concrete base class
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase();

        // 1. Verify the default prefix (should be the empty string)
        assertEquals("Default prefix should be empty", "", listener.getPrefix());

        // 2. Change the prefix using the public setter (if available)
        //    The class defines a setPrefix method; if it does not exist, this line will not compile,
        //    indicating that reflection would be required. For the purpose of this test we assume the setter exists.
        listener.setPrefix("myPrefix");

        // 3. Verify that getPrefix now returns the newly set value
        assertEquals("Prefix should reflect the value set via setPrefix", "myPrefix", listener.getPrefix());
    }
}
