package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusUtil#containsMatch(int, String)}.
 */
public class StatusUtil_containsMatch_13_STest {

    @Test
    public void testContainsMatch() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Prepare a list of Status objects with different levels and messages
        List<Status> statusList = new ArrayList<>();
        statusList.add(new InfoStatus("Initialization complete", null)); // level INFO
        statusList.add(new ErrorStatus("Fatal error while starting", null)); // level ERROR

        // The StatusManager should return a copy of this list
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Create the utility under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // ----- act & assert ---------------------------------------------------
        // 1. Look for an ERROR level message containing "Fatal"
        boolean containsError = statusUtil.containsMatch(Status.ERROR, "Fatal");
        assertThat("Should find an ERROR status matching the regex", containsError, is(true));

        // 2. Look for a WARN level message containing "Initialization"
        //    (WARN is higher than INFO, so INFO should not be considered)
        boolean containsWarn = statusUtil.containsMatch(Status.WARN, "Initialization");
        assertThat("INFO status should not be returned for WARN level query", containsWarn, is(false));

        // 3. Look for an INFO level message containing "complete" (case‑insensitive)
        //    The regex must match the whole message; therefore we wrap it with .*.
        boolean containsInfo = statusUtil.containsMatch(Status.INFO, "(?i).*complete.*");
        assertThat("Should find an INFO status matching case‑insensitive regex", containsInfo, is(true));
    }
}
