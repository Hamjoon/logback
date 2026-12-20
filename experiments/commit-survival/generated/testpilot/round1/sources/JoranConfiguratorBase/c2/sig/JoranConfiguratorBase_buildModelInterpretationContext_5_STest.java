package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Test for {@link JoranConfiguratorBase#buildModelInterpretationContext()}.
 */
public class JoranConfiguratorBase_buildModelInterpretationContext_5_STest {

    /**
     * Minimal concrete subclass of {@link JoranConfiguratorBase} that supplies the
     * abstract methods with no‑op implementations. This allows us to instantiate the
     * configurator and invoke {@code buildModelInterpretationContext()}.
     */
    private static class MinimalConfigurator extends JoranConfiguratorBase {
        MinimalConfigurator() {
            setContext(new ContextBase());
        }

        @Override
        public void addInstanceRules(ch.qos.logback.core.joran.spi.RuleStore rs) {
            // no‑op for this test
        }

        @Override
        public void addImplicitRules(ch.qos.logback.core.joran.spi.RuleStore rs) {
            // no‑op for this test
        }

        @Override
        public void addModelHandlerRules(ch.qos.logback.core.joran.spi.RuleStore rs) {
            // no‑op for this test
        }
    }

    @Test
    public void testBuildModelInterpretationContext() throws Exception {
        // Arrange – create the configurator
        MinimalConfigurator configurator = new MinimalConfigurator();

        // Act – build the model interpretation context
        configurator.buildModelInterpretationContext();

        // Retrieve the created SaxEventInterpretationContext via the protected getter
        SaxEventInterpretationContext ctx = configurator.getModelInterpretationContext();
        assertNotNull("ModelInterpretationContext should not be null", ctx);

        // Use reflection to obtain the internal map that holds model → handler bindings
        Field mapField = SaxEventInterpretationContext.class.getDeclaredField("modelHandlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> modelHandlerMap = (Map<Class<?>, Object>) mapField.get(ctx);
        assertNotNull("Internal modelHandlerMap should not be null", modelHandlerMap);

        // Verify that the expected model classes have been registered with the correct handlers
        assertTrue("IfModel should be registered", modelHandlerMap.containsKey(IfModel.class));
        assertThat("Handler for IfModel should be an instance of IfModelHandler",
                modelHandlerMap.get(IfModel.class), Matchers.instanceOf(IfModelHandler.class));

        assertTrue("ThenModel should be registered", modelHandlerMap.containsKey(ThenModel.class));
        assertThat("Handler for ThenModel should be an instance of ThenModelHandler",
                modelHandlerMap.get(ThenModel.class), Matchers.instanceOf(ThenModelHandler.class));

        assertTrue("ElseModel should be registered", modelHandlerMap.containsKey(ElseModel.class));
        assertThat("Handler for ElseModel should be an instance of ElseModelHandler",
                modelHandlerMap.get(ElseModel.class), Matchers.instanceOf(ElseModelHandler.class));
    }
}
