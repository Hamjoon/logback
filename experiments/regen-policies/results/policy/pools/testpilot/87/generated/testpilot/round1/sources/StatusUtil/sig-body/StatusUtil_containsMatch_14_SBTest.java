package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link StatusUtil#containsMatch(String)}.
 */
public class StatusUtil_containsMatch_14_SBTest {

    @Test
    public void testContainsMatch() {
        // ----- arrange -------------------------------------------------------
        // mock a Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // create a few Status objects with known messages
        List<Status> statusList = new ArrayList<>();
        statusList.add(new InfoStatus("alpha", this));
        statusList.add(new InfoStatus("beta", this));
        statusList.add(new InfoStatus("gamma", this));

        // make the mocked StatusManager return the list above
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // instantiate the class under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // ----- act & assert --------------------------------------------------
        // a regex that matches the beginning of one of the messages
        boolean matchesBeta = statusUtil.containsMatch("be.*");
        assertThat(matchesBeta, Matchers.is(true));

        // a regex that does NOT match any message
        boolean matchesDelta = statusUtil.containsMatch("de.*");
        assertThat(matchesDelta, Matchers.is(false));
    }
}
