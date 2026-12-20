package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Test for {@link JoranConfiguratorBase#getInterpretationContext()}.
 */
public class JoranConfiguratorBase_getInterpretationContext_6_SBTest {

    /**
     * Minimal concrete subclass of {@link JoranConfiguratorBase} required for instantiation.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        // No @Override annotation to avoid compilation issues with differing signatures
        protected void addInstanceRules(ch.qos.logback.core.joran.spi.RuleStore rs) {
            // No rules needed for this test.
        }
    }

    @Test
    public void testGetInterpretationContext() {
        // Arrange: create configurator and mock collaborators
        TestConfigurator configurator = new TestConfigurator();

        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockContext);

        // Inject the mock interpreter into the configurator via reflection
        try {
            Field field = JoranConfiguratorBase.class.getDeclaredField("saxEventInterpreter");
            field.setAccessible(true);
            field.set(configurator, mockInterpreter);
        } catch (Exception e) {
            fail("Failed to inject mock SaxEventInterpreter: " + e);
        }

        // Act: invoke the method under test
        SaxEventInterpretationContext result = configurator.getInterpretationContext();

        // Assert: the returned context is exactly the mock we supplied
        assertSame("The returned context should be the one provided by the interpreter",
                mockContext, result);

        // Verify that the configurator delegated the call to the interpreter
        Mockito.verify(mockInterpreter).getSaxEventInterpretationContext();
    }
}
