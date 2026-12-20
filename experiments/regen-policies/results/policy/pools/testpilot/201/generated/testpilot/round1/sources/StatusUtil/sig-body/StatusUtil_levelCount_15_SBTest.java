package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link StatusUtil#levelCount(int, long)}.
 */
public class StatusUtil_levelCount_15_SBTest {

    @Test
    public void testLevelCount() {
        // ----- arrange -------------------------------------------------------
        // mock the Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // create a list of Status objects with different levels
        List<Status> statusList = new ArrayList<>();

        // three INFO (level = CoreConstants.INFO), two WARN, one ERROR
        for (int i = 0; i < 3; i++) {
            StatusBase info = new StatusBase(CoreConstants.INFO, "info-" + i);
            info.setTimeStamp(System.currentTimeMillis());
            statusList.add(info);
        }
        for (int i = 0; i < 2; i++) {
            StatusBase warn = new StatusBase(CoreConstants.WARN, "warn-" + i);
            warn.setTimeStamp(System.currentTimeMillis());
            statusList.add(warn);
        }
        StatusBase error = new StatusBase(CoreConstants.ERROR, "error");
        error.setTimeStamp(System.currentTimeMillis());
        statusList.add(error);

        // make the mocked StatusManager return the prepared list
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // instantiate the class under test
        StatusUtil statusUtil = new StatusUtil(mockContext);

        // ----- act -----------------------------------------------------------
        // use a threshold of 0 so that all entries are considered
        int infoCount = statusUtil.levelCount(CoreConstants.INFO, 0L);
        int warnCount = statusUtil.levelCount(CoreConstants.WARN, 0L);
        int errorCount = statusUtil.levelCount(CoreConstants.ERROR, 0L);
        int unknownCount = statusUtil.levelCount(9999, 0L); // level that does not exist

        // ----- assert --------------------------------------------------------
        assertEquals("INFO count should be 3", 3, infoCount);
        assertEquals("WARN count should be 2", 2, warnCount);
        assertEquals("ERROR count should be 1", 1, errorCount);
        assertEquals("Unknown level should be 0", 0, unknownCount);
    }
}
