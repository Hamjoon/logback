package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Fixed test for {@link StatusUtil#matchCount(String)}.
 *
 * The original test used {@code BasicStatusManager}, which is not available in the
 * class‑path of the execution environment.  Instead we mock {@link StatusManager}
 * and provide a pre‑populated list of {@link Status} objects.  This keeps the test
 * self‑contained and independent of the concrete implementation of {@code StatusManager}.
 */
public class StatusUtil_matchCount_16_SBTest {

    @Test
    public void testMatchCount() {
        // Prepare a list of Status entries that will be returned by the mocked StatusManager
        List<Status> statusList = new ArrayList<>();
        statusList.add(new InfoStatus("abc123", this));
        statusList.add(new InfoStatus("abc456", this));
        statusList.add(new InfoStatus("def789", this));

        // Mock a StatusManager to return the prepared list
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Mock a Context to return the mocked StatusManager
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create the StatusUtil under test
        StatusUtil util = new StatusUtil(mockContext);

        // Verify that the regex "^abc" matches the two "abc..." messages
        int abcCount = util.matchCount("^abc");
        assertEquals("Expected two status messages starting with 'abc'", 2, abcCount);

        // Verify that the regex "^def" matches the single "def..." message
        int defCount = util.matchCount("^def");
        assertEquals("Expected one status message starting with 'def'", 1, defCount);

        // Verify that a non‑matching regex yields zero matches
        int xyzCount = util.matchCount("^xyz");
        assertEquals("Expected no status messages starting with 'xyz'", 0, xyzCount);
    }
}
