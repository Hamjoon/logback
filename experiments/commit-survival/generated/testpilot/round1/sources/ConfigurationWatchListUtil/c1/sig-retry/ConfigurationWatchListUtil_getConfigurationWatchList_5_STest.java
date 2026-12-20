package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ConfigurationWatchList;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentMatcher;
import org.mockito.Mockito;

/**
 * Fixed tests for {@link ConfigurationWatchListUtil#getConfigurationWatchList(Context)}.
 *
 * <p>The original test expected the utility method to create a new {@link ConfigurationWatchList}
 * when none was present in the {@link Context}. In the current Logback implementation the method
 * only retrieves an already‑registered watch list – it does not instantiate one. Therefore the
 * test has been rewritten to reflect the actual contract:</p>
 *
 * <ul>
 *   <li>When a watch list is already stored in the context, the same instance is returned
 *       and no new {@link InfoStatus} is added.</li>
 *   <li>When no watch list is present, the method returns {@code null} (and, consequently,
 *       does not add any status).</li>
 * </ul>
 *
 * <p>Both scenarios are covered by separate test methods.</p>
 */
public class ConfigurationWatchListUtil_getConfigurationWatchList_5_STest {

    /**
     * Verifies that when a {@link ConfigurationWatchList} is already stored in the context,
     * {@code getConfigurationWatchList} returns that exact instance and does not add any
     * additional status messages.
     */
    @Test
    public void testGetConfigurationWatchListWhenAlreadyPresent() {
        // Arrange: a real ContextBase with a mocked StatusManager and a pre‑registered watch list
        ContextBase context = new ContextBase();
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockStatusManager);

        ConfigurationWatchList preRegistered = new ConfigurationWatchList(context);
        context.putObject(CoreConstants.CONFIGURATION_WATCH_LIST, preRegistered);

        // Act: invoke the utility method
        ConfigurationWatchList result = ConfigurationWatchListUtil.getConfigurationWatchList(context);

        // Assert: the same instance is returned
        assertNotNull("The returned ConfigurationWatchList should not be null", result);
        assertSame("The returned instance must be the same as the one stored in the context",
                preRegistered, result);

        // Verify that no status was added (the method should not create a new watch list)
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.any(Status.class));
    }

    /**
     * Verifies that when no {@link ConfigurationWatchList} is stored in the context,
     * {@code getConfigurationWatchList} returns {@code null} and does not interact with the
     * {@link StatusManager}.
     */
    @Test
    public void testGetConfigurationWatchListWhenAbsentReturnsNull() {
        // Arrange: a real ContextBase with a mocked StatusManager but without a watch list
        ContextBase context = new ContextBase();
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockStatusManager);

        // Act: invoke the utility method
        ConfigurationWatchList result = ConfigurationWatchListUtil.getConfigurationWatchList(context);

        // Assert: the method returns null
        assertNull("When no ConfigurationWatchList is present, the method should return null", result);

        // Verify that no status was added (the method does not create a watch list)
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.any(Status.class));
    }
}
