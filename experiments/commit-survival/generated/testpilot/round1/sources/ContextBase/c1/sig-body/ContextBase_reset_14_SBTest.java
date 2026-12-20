package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.util.LifeCycleManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ContextBase#reset()}.
 *
 * The test verifies that:
 * <ul>
 *   <li>All properties are cleared.</li>
 *   <li>All objects are cleared.</li>
 *   <li>The internal {@code LifeCycleManager} receives a {@code reset()} call.</li>
 * </ul>
 */
public class ContextBase_reset_14_SBTest {

    @Test
    public void testReset() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a ContextBase instance with some state
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        // add a property and an object – they must disappear after reset()
        context.putProperty("myProp", "myValue");
        Object myObj = new Object();
        context.putObject("myObj", myObj);

        // -----------------------------------------------------------------
        // 2. Replace the internal LifeCycleManager with a Mockito mock
        // -----------------------------------------------------------------
        LifeCycleManager mockManager = Mockito.mock(LifeCycleManager.class);

        // The field is named "lifeCycleManager" in ContextBase (private)
        Field lcField = ContextBase.class.getDeclaredField("lifeCycleManager");
        lcField.setAccessible(true);
        lcField.set(context, mockManager);

        // -----------------------------------------------------------------
        // 3. Invoke reset()
        // -----------------------------------------------------------------
        context.reset();

        // -----------------------------------------------------------------
        // 4. Verify that the LifeCycleManager's reset() was called exactly once
        // -----------------------------------------------------------------
        Mockito.verify(mockManager, Mockito.times(1)).reset();

        // -----------------------------------------------------------------
        // 5. Verify that the property and object maps are now empty
        // -----------------------------------------------------------------
        assertNull("Property should be cleared after reset()", context.getProperty("myProp"));
        assertNull("Object should be cleared after reset()", context.getObject("myObj"));
    }
}
