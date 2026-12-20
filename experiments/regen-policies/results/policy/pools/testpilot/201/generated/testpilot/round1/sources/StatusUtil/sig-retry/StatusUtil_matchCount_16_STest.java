package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.StatusUtil;   // corrected import
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link StatusUtil#matchCount(String)}.
 */
public class StatusUtil_matchCount_16_STest {

    @Test
    public void testMatchCount() {
        // ----- arrange -------------------------------------------------------
        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create three mock Status objects with distinct messages
        Status status1 = Mockito.mock(Status.class);
        Mockito.when(status1.getMessage()).thenReturn("Database connection established");
        Status status2 = Mockito.mock(Status.class);
        Mockito.when(status2.getMessage()).thenReturn("Failed to connect to database");
        Status status3 = Mockito.mock(Status.class);
        Mockito.when(status3.getMessage()).thenReturn("User login successful");

        // The StatusManager will return the list of the above statuses
        List<Status> statusList = Arrays.asList(status1, status2, status3);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // ----- act -----------------------------------------------------------
        StatusUtil util = new StatusUtil(mockContext);
        int count = util.matchCount("database");          // case‑sensitive search
        int caseInsensitiveCount = util.matchCount("(?i)database"); // case‑insensitive

        // ----- assert --------------------------------------------------------
        // Two messages contain the word "database"
        assertEquals(2, count);
        // The case‑insensitive pattern should yield the same result
        assertEquals(2, caseInsensitiveCount);
    }
}
