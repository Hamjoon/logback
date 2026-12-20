package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests the protected {@code addModelHandlerAssociations} method of
 * {@link JoranConfiguratorBase}. The test creates a concrete subclass that
 * exposes the method, invokes it on a fresh {@link DefaultProcessor} and
 * verifies that the expected model‑handler associations have been registered.
 */
public class JoranConfiguratorBase_addModelHandlerAssociations_7_STest {

    /**
     * Minimal concrete subclass that makes the protected method public for testing.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {
        // The configure method is abstract in the base class; we provide a no‑op implementation.
        @Override
        public void configure(SaxEventInterpretationContext context) {
            // no‑op – not needed for this test
        }

        /** Exposes the protected method so the test can call it. */
        public void exposeAddModelHandlerAssociations(DefaultProcessor processor) {
            super.addModelHandlerAssociations(processor);
        }
    }

    @Test
    public void testAddModelHandlerAssociations() throws Exception {
        // Arrange: create the test configurator and a fresh processor.
        TestConfigurator configurator = new TestConfigurator();

        // DefaultProcessor requires a Context and a ModelInterpretationContext.
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefaultProcessor processor = new DefaultProcessor(context, mic);

        // Act: invoke the method under test.
        configurator.exposeAddModelHandlerAssociations(processor);

        // The processor keeps its associations in a private map called "modelHandlerMap".
        // Use reflection to obtain that map and verify its contents.
        Field mapField = DefaultProcessor.class.getDeclaredField("modelHandlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> modelHandlerMap = (Map<Class<?>, Object>) mapField.get(processor);

        // Assert: the map must contain the expected entries.
        assertNotNull("IfModel handler should be registered", modelHandlerMap.get(IfModel.class));
        assertTrue("IfModel handler must be an instance of IfModelHandler",
                modelHandlerMap.get(IfModel.class) instanceof IfModelHandler);

        assertNotNull("ThenModel handler should be registered", modelHandlerMap.get(ThenModel.class));
        assertTrue("ThenModel handler must be an instance of ThenModelHandler",
                modelHandlerMap.get(ThenModel.class) instanceof ThenModelHandler);

        assertNotNull("ElseModel handler should be registered", modelHandlerMap.get(ElseModel.class));
        assertTrue("ElseModel handler must be an instance of ElseModelHandler",
                modelHandlerMap.get(ElseModel.class) instanceof ElseModelHandler);
    }
}
