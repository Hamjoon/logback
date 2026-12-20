package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_containsMatch_14_STest {

    @Test
    public void testContainsMatch() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // Create a list of Status objects with known messages
        List<Status> statusList = new ArrayList<>();
        statusList.add(new InfoStatus("Initialization complete", this));
        statusList.add(new InfoStatus("Failed to start component X", this));

        // Wire the mocks
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Create the utility under test
        StatusUtil util = new StatusUtil(mockContext);

        // ----- act & assert ---------------------------------------------------
        // Positive match – exact substring
        assertTrue("Should find 'Initialization' in the status messages",
                util.containsMatch("Initialization"));

        // Positive match – regex pattern
        assertTrue("Should match regex 'Failed.*component X'",
                util.containsMatch("Failed.*component X"));

        // Negative match – string not present
        assertFalse("Should not find 'nonexistent' in the status messages",
                util.containsMatch("nonexistent"));
    }
}
