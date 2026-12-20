package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.InfoStatus;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link StatusUtil#matchCount(String)}.
 */
public class StatusUtil_matchCount_16_STest {

    @Test
    public void testMatchCount() {
        // ----- arrange -------------------------------------------------------
        // Mock a Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // Create a few Status objects with known messages
        List<InfoStatus> statusList = new ArrayList<>();
        statusList.add(new InfoStatus("foo", null));
        statusList.add(new InfoStatus("bar", null));
        statusList.add(new InfoStatus("foobar", null));

        // Wire the mocks
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(new ArrayList<>(statusList));

        // Instance under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // ----- act & assert ---------------------------------------------------
        // Regex that should match "foo" and "foobar"
        int countFoo = statusUtil.matchCount("foo");
        assertEquals("Expected 2 matches for regex \"foo\"", 2, countFoo);

        // Regex that matches nothing
        int countBaz = statusUtil.matchCount("baz");
        assertEquals("Expected 0 matches for regex \"baz\"", 0, countBaz);

        // Regex that should match "bar" and "foobar"
        int countBar = statusUtil.matchCount(".*bar.*");
        assertEquals("Expected 2 matches for regex \".*bar.*\"", 2, countBar);
    }
}
