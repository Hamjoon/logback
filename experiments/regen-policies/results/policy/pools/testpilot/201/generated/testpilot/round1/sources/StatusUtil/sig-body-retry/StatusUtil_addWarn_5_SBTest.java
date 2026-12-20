package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.BasicStatusManager;   // <-- use the available implementation
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class StatusUtil_addWarn_5_SBTest {

    @Test
    public void testAddWarn() {
        // Arrange: create a real context with a basic status manager
        ContextBase context = new ContextBase();
        BasicStatusManager statusManager = new BasicStatusManager(); // <-- replaced SimpleStatusManager
        context.setStatusManager(statusManager);
        StatusUtil statusUtil = new StatusUtil(context);

        // Act: invoke addWarn with a known caller and message
        Object caller = this;
        String message = "Test warning message";
        statusUtil.addWarn(caller, message);

        // Assert: the status manager should contain exactly one WarnStatus with the correct data
        assertEquals("Exactly one status should have been added", 1, statusManager.getCopyOfStatusList().size());

        Status status = statusManager.getCopyOfStatusList().get(0);
        assertTrue("The added status should be a WarnStatus", status instanceof WarnStatus);
        assertEquals("The warning message should match", message, status.getMessage());
        assertSame("The caller (origin) should be the same object passed to addWarn", caller, status.getOrigin());
    }
}
