package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link StatusUtil#getHighestLevel(long)}.
 */
public class StatusUtil_getHighestLevel_9_SBTest {

    @Test
    public void testGetHighestLevel() {
        // Create a spy of the real StatusUtil so we can stub the protected helper method.
        StatusUtil util = Mockito.spy(new StatusUtil());

        // --------------------------------------------------------------------
        // Scenario 1: non‑empty filtered list – expect the highest level (ERROR).
        // --------------------------------------------------------------------
        List<Status> listWithVariousLevels = new ArrayList<>();

        // INFO level status
        StatusBase info = new StatusBase();
        info.setLevel(Status.INFO);
        listWithVariousLevels.add(info);

        // WARN level status
        StatusBase warn = new StatusBase();
        warn.setLevel(Status.WARN);
        listWithVariousLevels.add(warn);

        // ERROR level status – this should be the result.
        StatusBase error = new StatusBase();
        error.setLevel(Status.ERROR);
        listWithVariousLevels.add(error);

        // Stub the protected filter method to return our custom list regardless of arguments.
        Mockito.doReturn(listWithVariousLevels)
               .when(util)
               .filterStatusListByTimeThreshold(Mockito.anyList(), Mockito.anyLong());

        int highest = util.getHighestLevel(0L);
        assertEquals("When the filtered list contains INFO, WARN and ERROR, the highest level must be ERROR",
                     Status.ERROR, highest);

        // --------------------------------------------------------------------
        // Scenario 2: empty filtered list – expect the default INFO level.
        // --------------------------------------------------------------------
        List<Status> emptyList = new ArrayList<>();
        Mockito.doReturn(emptyList)
               .when(util)
               .filterStatusListByTimeThreshold(Mockito.anyList(), Mockito.anyLong());

        int highestWhenEmpty = util.getHighestLevel(0L);
        assertEquals("When the filtered list is empty, the method should return INFO as the default level",
                     Status.INFO, highestWhenEmpty);
    }
}
