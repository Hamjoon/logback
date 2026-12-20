package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_getRetrospective_6_SBTest {

    @Test
    public void testGetRetrospective() {
        // Create an anonymous concrete instance of the abstract base class
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {};

        // Verify the default retrospective threshold (should be 0)
        assertEquals("Default retrospective threshold should be 0", 0L, listener.getRetrospective());

        // Change the retrospective threshold using the public setter
        long newThreshold = 12345L;
        listener.setRetrospectiveThreshold(newThreshold);

        // Verify that getRetrospective returns the value that was set
        assertEquals("Retrospective threshold should reflect the value set via setter",
                newThreshold, listener.getRetrospective());
    }
}
