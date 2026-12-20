package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;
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
    public void testAddModelHandlerAssociations() {
        // Arrange: create the test configurator and a fresh processor.
        TestConfigurator configurator = new TestConfigurator();
        DefaultProcessor processor = new DefaultProcessor();

        // Act: invoke the method under test.
        configurator.exposeAddModelHandlerAssociations(processor);

        // Assert: the processor must contain the expected handler mappings.
        assertNotNull("IfModel handler should be registered", processor.getModelHandler(IfModel.class));
        assertTrue("IfModel handler must be an instance of IfModelHandler",
                processor.getModelHandler(IfModel.class) instanceof IfModelHandler);

        assertNotNull("ThenModel handler should be registered", processor.getModelHandler(ThenModel.class));
        assertTrue("ThenModel handler must be an instance of ThenModelHandler",
                processor.getModelHandler(ThenModel.class) instanceof ThenModelHandler);

        assertNotNull("ElseModel handler should be registered", processor.getModelHandler(ElseModel.class));
        assertTrue("ElseModel handler must be an instance of ElseModelHandler",
                processor.getModelHandler(ElseModel.class) instanceof ElseModelHandler);
    }
}
