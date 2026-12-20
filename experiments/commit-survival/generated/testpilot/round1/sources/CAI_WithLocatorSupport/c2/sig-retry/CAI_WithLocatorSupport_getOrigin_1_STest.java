package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import static org.mockito.Mockito.*;

/**
 * Tests the protected {@code getOrigin()} method of {@link CAI_WithLocatorSupport}.
 * The test creates an anonymous concrete instance, verifies the default value,
 * then injects a custom origin via reflection and checks that the method returns
 * the injected value.
 */
public class CAI_WithLocatorSupport_getOrigin_1_STest {

    @Test
    public void testGetOrigin() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a concrete instance of CAI_WithLocatorSupport.
        //    The constructor requires a Context and a SaxEventInterpreter,
        //    both of which can be safely mocked because the test does not
        //    depend on their behaviour.
        // -----------------------------------------------------------------
        Context mockContext = mock(Context.class);
        SaxEventInterpreter mockInterpreter = mock(SaxEventInterpreter.class);

        CAI_WithLocatorSupport cai = new CAI_WithLocatorSupport(mockContext, mockInterpreter) {
            // No additional behaviour needed for this test.
        };

        // -----------------------------------------------------------------
        // 2. Access the protected getOrigin() method via reflection.
        // -----------------------------------------------------------------
        Method getOriginMethod = CAI_WithLocatorSupport.class
                .getDeclaredMethod("getOrigin");
        getOriginMethod.setAccessible(true);

        // -----------------------------------------------------------------
        // 3. Verify the default origin is null.
        // -----------------------------------------------------------------
        Object initialOrigin = getOriginMethod.invoke(cai);
        assertNull("Origin should be null before it is set", initialOrigin);

        // -----------------------------------------------------------------
        // 4. Inject a dummy origin into the private 'origin' field.
        // -----------------------------------------------------------------
        Object expectedOrigin = new Object();
        Field originField = CAI_WithLocatorSupport.class
                .getDeclaredField("origin");
        originField.setAccessible(true);
        originField.set(cai, expectedOrigin);

        // -----------------------------------------------------------------
        // 5. Verify that getOrigin() now returns the injected object.
        // -----------------------------------------------------------------
        Object actualOrigin = getOriginMethod.invoke(cai);
        assertSame("Origin should be the object that was set via reflection",
                expectedOrigin, actualOrigin);
    }
}
