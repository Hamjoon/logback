package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link StatusUtil#containsMatch(String)}.
 * <p>
 * The original test failed because {@link StatusUtil} does not provide a
 * no‑argument constructor. It requires either a {@link StatusManager} or a
 * {@link Context}.  We create a mock {@link Context} that returns a mock
 * {@link StatusManager} with an empty status list, which matches the original
 * test scenario (no status messages registered).
 * </p>
 */
public class StatusUtil_containsMatch_14_STest {

    @Test
    public void testContainsMatch() {
        // -----------------------------------------------------------------
        // Arrange – create a mock Context that supplies an empty StatusManager
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        // The utility queries the status manager for a copy of the status list.
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        Mockito.when(mockStatusManager.getCopyOfStatusList()).thenReturn(
                new java.util.ArrayList<>()
        );

        // -----------------------------------------------------------------
        // Act – instantiate the utility with the mocked Context
        // -----------------------------------------------------------------
        StatusUtil util = new StatusUtil(mockContext);

        // -----------------------------------------------------------------
        // Assert – no statuses present → any regex should not match
        // -----------------------------------------------------------------
        assertFalse("Expected no match when no statuses are present",
                util.containsMatch(".*"));

        // -----------------------------------------------------------------
        // Assert – null regex should be handled gracefully (return false)
        // -----------------------------------------------------------------
        assertFalse("Expected false for a null regex argument",
                util.containsMatch(null));
    }
}
