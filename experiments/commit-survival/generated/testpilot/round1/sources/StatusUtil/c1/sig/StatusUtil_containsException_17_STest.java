package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import static org.junit.Assert.*;

public class StatusUtil_containsException_17_STest {

    @Test
    public void testContainsException() {
        // ------------------------------------------------------------
        // Set up a real Context with a BasicStatusManager and add a
        // Status that carries an IllegalArgumentException.
        // ------------------------------------------------------------
        Context context = new ContextBase();
        BasicStatusManager statusManager = new BasicStatusManager();
        context.setStatusManager(statusManager);

        // Status that contains an IllegalArgumentException
        IllegalArgumentException iae = new IllegalArgumentException("test exception");
        Status errorStatus = new ErrorStatus("error with IAE", this, iae);
        statusManager.add(errorStatus);

        // Status that does NOT contain an exception (InfoStatus has no throwable)
        Status infoStatus = new ch.qos.logback.core.status.InfoStatus("just info", this);
        statusManager.add(infoStatus);

        // ------------------------------------------------------------
        // Create the StatusUtil instance under test.
        // ------------------------------------------------------------
        StatusUtil statusUtil = new StatusUtil(context);

        // ------------------------------------------------------------
        // Verify that the utility correctly detects the presence of the
        // IllegalArgumentException and correctly reports the absence of a
        // NullPointerException.
        // ------------------------------------------------------------
        assertTrue("Should detect IllegalArgumentException in the status list",
                statusUtil.containsException(IllegalArgumentException.class));

        assertFalse("Should not detect NullPointerException in the status list",
                statusUtil.containsException(NullPointerException.class));
    }
}
