package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code getOrigin()} method of {@link CAI_WithLocatorSupport}.
 * The test creates an anonymous concrete instance, verifies the default value,
 * then injects a custom origin via reflection and checks that the method returns
 * the injected value.
 */
public class CAI_WithLocatorSupport_getOrigin_1_STest {

    @Test
    public void testGetOrigin() throws Exception {
        // Create a concrete instance of the abstract (or concrete) class.
        CAI_WithLocatorSupport cai = new CAI_WithLocatorSupport() {
            // No additional behaviour needed for this test.
        };

        // Access the protected getOrigin() method via reflection.
        Method getOriginMethod = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        getOriginMethod.setAccessible(true);

        // 1. Verify the default origin is null.
        Object initialOrigin = getOriginMethod.invoke(cai);
        assertNull("Origin should be null before it is set", initialOrigin);

        // Prepare a dummy origin object.
        Object expectedOrigin = new Object();

        // 2. Inject the dummy origin into the private 'origin' field.
        Field originField = CAI_WithLocatorSupport.class.getDeclaredField("origin");
        originField.setAccessible(true);
        originField.set(cai, expectedOrigin);

        // 3. Verify that getOrigin() now returns the injected object.
        Object actualOrigin = getOriginMethod.invoke(cai);
        assertSame("Origin should be the object that was set via reflection", expectedOrigin, actualOrigin);
    }
}
