package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.LifeCycleManager;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#getLifeCycleManager()}.
 */
public class ContextBase_getLifeCycleManager_23_SBTest {

    @Test
    public void testGetLifeCycleManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: retrieve the LifeCycleManager twice
        LifeCycleManager firstCall = context.getLifeCycleManager();
        LifeCycleManager secondCall = context.getLifeCycleManager();

        // Assert: the manager is not null
        assertNotNull("LifeCycleManager should not be null on first call", firstCall);

        // Assert: subsequent calls return the same instance (singleton behaviour)
        assertSame("Subsequent calls should return the same LifeCycleManager instance",
                firstCall, secondCall);

        // Additional sanity check: the manager should be able to register a LifeCycle
        // without throwing an exception.
        LifeCycle dummyLifeCycle = Mockito.mock(LifeCycle.class);
        try {
            firstCall.registerLifeCycle(dummyLifeCycle);
        } catch (Exception e) {
            fail("registerLifeCycle should not throw an exception: " + e.getMessage());
        }

        // Verify that the dummy LifeCycle is indeed registered (size > 0)
        assertThat("LifeCycleManager should contain at least one registered LifeCycle after registration",
                firstCall.getLifeCycles().size(), Matchers.greaterThan(0));
    }
}
