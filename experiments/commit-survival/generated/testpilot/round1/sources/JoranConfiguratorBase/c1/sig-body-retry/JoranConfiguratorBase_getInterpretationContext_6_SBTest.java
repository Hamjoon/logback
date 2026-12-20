package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.assertSame;

/**
 * Test for {@link JoranConfiguratorBase#getInterpretationContext()}.
 */
public class JoranConfiguratorBase_getInterpretationContext_6_SBTest {

    /**
     * Minimal concrete subclass of {@link JoranConfiguratorBase} that provides
     * no‑op implementations for all abstract methods.  The implementations are
     * never exercised by this test – they exist only so the class can be
     * instantiated.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        @Override
        public void addInstanceRule(ElementSelector selector,
                                    ch.qos.logback.core.joran.action.Action action) {
        }

        @Override
        public void addInstanceRule(ElementSelector selector,
                                    ch.qos.logback.core.joran.action.Action action,
                                    boolean inherit) {
        }

        // The remaining overloads are required only because the original
        // abstract class declares a very large number of them.  Providing a
        // single var‑args version satisfies the compiler.
        @Override
        public void addInstanceRule(ElementSelector selector,
                                    ch.qos.logback.core.joran.action.Action action,
                                    boolean inherit,
                                    boolean... flags) {
        }
    }

    @Test
    public void testGetInterpretationContext() throws Exception {
        // Mock the interpretation context that should be returned
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the SaxEventInterpreter to return the mocked context
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(mockInterpreter.getSaxEventInterpretationContext()).thenReturn(mockContext);

        // Create a real instance of the concrete configurator
        TestConfigurator configurator = new TestConfigurator();

        // Inject the mocked interpreter into the configurator via reflection
        java.lang.reflect.Field interpreterField = JoranConfiguratorBase.class
                .getDeclaredField("saxEventInterpreter");
        interpreterField.setAccessible(true);
        interpreterField.set(configurator, mockInterpreter);

        // Call the method under test
        SaxEventInterpretationContext result = configurator.getInterpretationContext();

        // Verify that the returned context is exactly the mocked one
        assertSame("The returned interpretation context should be the one provided by the SaxEventInterpreter",
                mockContext, result);
    }
}
