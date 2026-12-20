package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.List;
import java.util.Arrays;

public class StatusUtil_containsMatch_14_SBTest {

    @Test
    public void testContainsMatch() {
        // Arrange – mock a StatusManager that returns a known list of Status objects
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        Status statusA = Mockito.mock(Status.class);
        Status statusB = Mockito.mock(Status.class);

        Mockito.when(statusA.getMessage()).thenReturn("Hello world");
        Mockito.when(statusB.getMessage()).thenReturn("Error occurred");

        List<Status> statusList = Arrays.asList(statusA, statusB);
        Mockito.when(mockManager.getCopyOfStatusList()).thenReturn(statusList);

        StatusUtil util = new StatusUtil(mockManager);

        // Act & Assert – positive matches
        assertTrue("Regex '^Hello' should match the first status message", util.containsMatch("^Hello"));
        assertTrue("Regex '^Error' should match the second status message", util.containsMatch("^Error"));

        // Act & Assert – negative match
        assertFalse("Regex '^Foo' should not match any status message", util.containsMatch("^Foo"));
    }
}
