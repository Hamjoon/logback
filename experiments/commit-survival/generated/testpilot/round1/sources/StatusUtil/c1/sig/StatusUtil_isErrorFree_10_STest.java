package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link StatusUtil#isErrorFree(long)}.
 */
public class StatusUtil_isErrorFree_10_STest {

    @Test
    public void testIsErrorFree() {
        // -----------------------------------------------------------------
        // Scenario 1 – the context contains an error status → isErrorFree = false
        // -----------------------------------------------------------------
        Context errorContext = Mockito.mock(Context.class);
        StatusManager errorStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(errorContext.getStatusManager()).thenReturn(errorStatusManager);

        List<Status> errorList = new ArrayList<>();
        errorList.add(new ErrorStatus("something went wrong", null)); // error level
        errorList.add(new InfoStatus("just info", null));            // non‑error level
        Mockito.when(errorStatusManager.getCopyOfStatusList()).thenReturn(errorList);

        StatusUtil errorUtil = new StatusUtil(errorContext);
        assertThat("Context with an error status should not be error‑free",
                errorUtil.isErrorFree(2L), is(false));

        // -----------------------------------------------------------------
        // Scenario 2 – the context contains only non‑error statuses → isErrorFree = true
        // -----------------------------------------------------------------
        Context okContext = Mockito.mock(Context.class);
        StatusManager okStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(okContext.getStatusManager()).thenReturn(okStatusManager);

        List<Status> okList = new ArrayList<>();
        okList.add(new InfoStatus("all good", null));
        okList.add(new InfoStatus("still good", null));
        Mockito.when(okStatusManager.getCopyOfStatusList()).thenReturn(okList);

        StatusUtil okUtil = new StatusUtil(okContext);
        assertThat("Context without error statuses should be error‑free",
                okUtil.isErrorFree(2L), is(true));
    }
}
