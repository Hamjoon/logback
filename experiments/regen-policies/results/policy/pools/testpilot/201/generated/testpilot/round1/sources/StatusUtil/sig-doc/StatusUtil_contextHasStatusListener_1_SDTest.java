package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_contextHasStatusListener_1_SDTest {

    @Test
    public void testContextHasStatusListener() {
        // Create a fresh Context instance – it starts with no StatusListener registered.
        Context context = new ContextBase();

        // The utility method should report false when there are no listeners.
        assertFalse("Expected no status listeners initially", 
                    StatusUtil.contextHasStatusListener(context));

        // Register a simple StatusListener.
        context.getStatusManager().add(new OnConsoleStatusListener());

        // Now the utility method should report true.
        assertTrue("Expected a status listener after registration", 
                   StatusUtil.contextHasStatusListener(context));
    }
}
