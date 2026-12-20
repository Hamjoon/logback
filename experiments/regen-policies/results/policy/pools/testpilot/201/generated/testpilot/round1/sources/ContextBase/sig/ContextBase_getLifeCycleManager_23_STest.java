package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link ContextBase#getLifeCycleManager()}.
 * Verifies that the method returns a non‑null manager,
 * that the same instance is returned on subsequent calls,
 * and that the returned object is of the expected inner type.
 */
public class ContextBase_getLifeCycleManager_23_STest {

    @Test
    public void testGetLifeCycleManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the LifeCycleManager twice
        ContextBase.LifeCycleManager managerFirstCall = context.getLifeCycleManager();
        ContextBase.LifeCycleManager managerSecondCall = context.getLifeCycleManager();

        // Assert: the manager is not null
        assertNotNull("LifeCycleManager should not be null", managerFirstCall);

        // Assert: both calls return the same instance (method is synchronized and caches the manager)
        assertSame("Subsequent calls must return the same LifeCycleManager instance",
                managerFirstCall, managerSecondCall);

        // Assert: the returned object is of the expected inner class type
        assertThat("Returned object should be an instance of ContextBase.LifeCycleManager",
                managerFirstCall, Matchers.instanceOf(ContextBase.LifeCycleManager.class));
    }
}
