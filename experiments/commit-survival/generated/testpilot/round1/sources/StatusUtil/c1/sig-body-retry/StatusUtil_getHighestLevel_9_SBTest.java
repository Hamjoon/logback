package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link StatusUtil#getHighestLevel(long)}.
 */
public class StatusUtil_getHighestLevel_9_SBTest {

    @Test
    public void testGetHighestLevel() {
        // StatusUtil does not have a no‑arg constructor; it needs a Context (or a StatusManager).
        // We provide a mock Context and then spy the instance so that we can stub the protected
        // filterStatusListByTimeThreshold method.
        Context mockContext = Mockito.mock(Context.class);
        StatusUtil util = Mockito.spy(new StatusUtil(mockContext));

        // --------------------------------------------------------------------
        // Scenario 1: non‑empty filtered list – expect the highest level (ERROR).
        // --------------------------------------------------------------------
        List<Status> listWithVariousLevels = new ArrayList<>();

        // INFO level status
        Status info = new InfoStatus("info", this);
        listWithVariousLevels.add(info);

        // WARN level status
        Status warn = new WarnStatus("warn", this);
        listWithVariousLevels.add(warn);

        // ERROR level status – this should be the result.
        Status error = new ErrorStatus("error", this);
        listWithVariousLevels.add(error);

        // Stub the protected filter method to return our custom list regardless of arguments.
        Mockito.doReturn(listWithVariousLevels)
               .when(util)
               .filterStatusListByTimeThreshold(Mockito.anyList(), Mockito.anyLong());

        int highest = util.getHighestLevel(0L);
        assertEquals(
                "When the filtered list contains INFO, WARN and ERROR, the highest level must be ERROR",
                Status.ERROR,
                highest);

        // --------------------------------------------------------------------
        // Scenario 2: empty filtered list – expect the default INFO level.
        // --------------------------------------------------------------------
        List<Status> emptyList = new ArrayList<>();
        Mockito.doReturn(emptyList)
               .when(util)
               .filterStatusListByTimeThreshold(Mockito.anyList(), Mockito.anyLong());

        int highestWhenEmpty = util.getHighestLevel(0L);
        assertEquals(
                "When the filtered list is empty, the method should return INFO as the default level",
                Status.INFO,
                highestWhenEmpty);
    }
}
