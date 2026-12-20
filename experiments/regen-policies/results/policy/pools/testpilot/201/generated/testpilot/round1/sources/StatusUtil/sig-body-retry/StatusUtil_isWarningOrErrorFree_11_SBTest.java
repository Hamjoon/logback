package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link StatusUtil#isWarningOrErrorFree(long)}.
 */
public class StatusUtil_isWarningOrErrorFree_11_SBTest {

    @Test
    public void testIsWarningOrErrorFree() {
        // Mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Scenario 1: only INFO level status → should be warning/error free
        List<Status> infoOnly = Collections.singletonList(
                new InfoStatus("All good", null)
        );
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(infoOnly);
        StatusUtil utilInfoOnly = new StatusUtil(mockContext);
        assertThat("INFO only should be warning/error free",
                utilInfoOnly.isWarningOrErrorFree(0L), Matchers.is(true));

        // Scenario 2: INFO and WARN level statuses → not warning/error free
        List<Status> infoAndWarn = Arrays.asList(
                new InfoStatus("All good", null),
                new WarnStatus("Potential issue", null)
        );
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(infoAndWarn);
        StatusUtil utilInfoAndWarn = new StatusUtil(mockContext);
        assertThat("INFO + WARN should NOT be warning/error free",
                utilInfoAndWarn.isWarningOrErrorFree(0L), Matchers.is(false));
    }
}
