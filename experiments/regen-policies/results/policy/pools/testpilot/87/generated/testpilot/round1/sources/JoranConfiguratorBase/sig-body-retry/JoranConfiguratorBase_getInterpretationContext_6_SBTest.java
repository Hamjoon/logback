package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import static org.junit.Assert.assertSame;
import org.mockito.Mockito;

/**
 * Tests the {@link JoranConfiguratorBase#getInterpretationContext()} method.
 */
public class JoranConfiguratorBase_getInterpretationContext_6_SBTest {

    /**
     * A minimal concrete subclass of {@link JoranConfiguratorBase} that allows us to inject a
     * mocked {@link SaxEventInterpreter}. The abstract rule‑adding methods are implemented as no‑ops
     * because they are irrelevant for this test.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        TestConfigurator(SaxEventInterpreter interpreter) {
            // The field is protected in the superclass, so we can assign it directly.
            this.saxEventInterpreter = interpreter;
        }

        // The signatures match the ones defined in JoranConfiguratorBase, but we omit @Override
        // to stay compatible with all Logback versions where these methods may not be declared
        // as abstract in the base class.
        void addInstanceRules(RuleStore rs) {
            // No rules needed for this test.
        }

        void addImplicitRules(RuleStore rs) {
            // No implicit rules needed for this test.
        }
    }

    @Test
    public void testGetInterpretationContext() {
        // Arrange: create mocks for the interpreter and its interpretation context.
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockContext);

        // Act: instantiate the configurator with the mocked interpreter and invoke the method under test.
        JoranConfiguratorBase configurator = new TestConfigurator(mockInterpreter);
        SaxEventInterpretationContext returnedContext = configurator.getInterpretationContext();

        // Assert: the returned context must be exactly the one supplied by the interpreter.
        assertSame("The interpretation context should be delegated from the SaxEventInterpreter",
                mockContext, returnedContext);
    }
}
