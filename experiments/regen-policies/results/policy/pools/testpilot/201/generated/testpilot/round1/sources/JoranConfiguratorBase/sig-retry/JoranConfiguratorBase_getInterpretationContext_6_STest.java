package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class JoranConfiguratorBase_getInterpretationContext_6_STest {

    @Test
    public void testGetInterpretationContext() throws Exception {
        // Create a mock that calls real methods (so getInterpretationContext() works)
        JoranConfiguratorBase configurator = Mockito.mock(JoranConfiguratorBase.class, Mockito.CALLS_REAL_METHODS);

        // Initially the interpretation context should be null
        assertNull("InterpretationContext should be null before initialization",
                configurator.getInterpretationContext());

        // Mock the required constructor arguments for SaxEventInterpretationContext
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // Prepare a new SaxEventInterpretationContext instance with the mocked arguments
        SaxEventInterpretationContext expectedContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Use reflection to set the protected field 'interpretationContext' in the configurator
        Field field = JoranConfiguratorBase.class.getDeclaredField("interpretationContext");
        field.setAccessible(true);
        field.set(configurator, expectedContext);

        // Now getInterpretationContext should return the instance we set
        SaxEventInterpretationContext actualContext = configurator.getInterpretationContext();
        assertNotNull("InterpretationContext should not be null after setting via reflection", actualContext);
        assertSame("InterpretationContext returned should be the same instance that was set",
                expectedContext, actualContext);
    }
}
