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

public class ContextBase_getLifeCycleManager_23_SDTest {

    @Test
    public void testGetLifeCycleManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the LifeCycleManager twice
        LifeCycleManager managerFirst = context.getLifeCycleManager();
        LifeCycleManager managerSecond = context.getLifeCycleManager();

        // Assert: the manager is not null
        assertNotNull("LifeCycleManager should not be null", managerFirst);

        // Assert: the returned object is of the expected type
        assertTrue("Returned object should be an instance of LifeCycleManager",
                managerFirst instanceof LifeCycleManager);

        // Assert: subsequent calls return the same instance (lazy‑initialised singleton)
        assertSame("Subsequent calls must return the same LifeCycleManager instance",
                managerFirst, managerSecond);
    }
}
