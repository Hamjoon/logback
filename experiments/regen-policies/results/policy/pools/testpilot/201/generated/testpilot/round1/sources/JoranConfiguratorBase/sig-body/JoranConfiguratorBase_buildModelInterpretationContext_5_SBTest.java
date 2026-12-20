package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests that {@link JoranConfiguratorBase#buildModelInterpretationContext()}
 * invokes {@code createAppenderBags()} on the {@link SaxEventInterpretationContext}
 * that it creates.
 */
public class JoranConfiguratorBase_buildModelInterpretationContext_5_SBTest {

    /**
     * A minimal concrete subclass of {@link JoranConfiguratorBase} that
     * supplies the abstract {@code addInstanceRules} method and overrides the
     * creation of the {@link SaxEventInterpretationContext} so that a Mockito
     * mock can be injected.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {

        private final SaxEventInterpretationContext mockContext;

        TestConfigurator(SaxEventInterpretationContext mockContext) {
            this.mockContext = mockContext;
        }

        // --------------------------------------------------------------------
        // Abstract method from the parent class – not needed for this test.
        // --------------------------------------------------------------------
        @Override
        protected void addInstanceRules(RuleStore rs) {
            // no rules required for this test
        }

        /**
         * {@link JoranConfiguratorBase} (via its superclass) creates the
         * {@link SaxEventInterpretationContext} inside
         * {@code buildModelInterpretationContext()}.  By overriding the
         * protected factory method we can supply our mock instead of the real
         * implementation.
         */
        @Override
        protected SaxEventInterpretationContext createModelInterpretationContext() {
            // The superclass stores the returned value in the private field
            // {@code modelInterpretationContext}.  Returning the mock is enough
            // because the field will be set to this instance.
            return mockContext;
        }
    }

    @Test
    public void testBuildModelInterpretationContext() throws Exception {
        // Arrange – create a mock interpretation context
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Instantiate the configurator that will use the mock
        TestConfigurator configurator = new TestConfigurator(mockContext);

        // Act – invoke the method under test
        configurator.buildModelInterpretationContext();

        // Assert – verify that the configurator asked the context to create the
        // appender bags exactly once.
        Mockito.verify(mockContext, Mockito.times(1)).createAppenderBags();

        // Additionally, ensure that the private field actually holds the mock
        // (helps to guarantee that our override worked as intended).
        Field f = JoranConfiguratorBase.class.getDeclaredField("modelInterpretationContext");
        f.setAccessible(true);
        Object fieldValue = f.get(configurator);
        assert fieldValue == mockContext : "modelInterpretationContext should be the mock instance";
    }
}
