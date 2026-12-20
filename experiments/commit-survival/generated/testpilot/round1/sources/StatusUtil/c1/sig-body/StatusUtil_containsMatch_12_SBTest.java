package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class StatusUtil_containsMatch_12_SBTest {

    @Test
    public void testContainsMatch() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Build a list of Status objects with known levels and messages
        List<Status> statusList = new ArrayList<>();
        // INFO level status whose message matches the regex "hello.*"
        statusList.add(new InfoStatus("hello world", mockContext));
        // WARN level status whose message does NOT match the regex
        statusList.add(new WarnStatus("something else", mockContext));
        // ERROR level status whose message matches the regex "error.*"
        statusList.add(new ErrorStatus("error occurred", mockContext));

        // The StatusManager should return the list we just built
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // Create the StatusUtil instance under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // ----- act & assert --------------------------------------------------
        // 1. Positive case: INFO level, regex matches the first status message
        assertTrue("Should find a matching INFO status",
                statusUtil.containsMatch(0L, CoreConstants.INFO_INT, "hello.*"));

        // 2. Negative case: INFO level, regex does not match any INFO message
        assertFalse("Should not find a matching INFO status for non‑matching regex",
                statusUtil.containsMatch(0L, CoreConstants.INFO_INT, "nonexistent.*"));

        // 3. Negative case: level mismatch (ERROR level asked but only INFO matches)
        assertFalse("Should not find a matching ERROR status when only INFO matches",
                statusUtil.containsMatch(0L, CoreConstants.ERROR_INT, "hello.*"));

        // 4. Positive case: ERROR level, regex matches the third status message
        assertTrue("Should find a matching ERROR status",
                statusUtil.containsMatch(0L, CoreConstants.ERROR_INT, "error.*"));
    }
}
