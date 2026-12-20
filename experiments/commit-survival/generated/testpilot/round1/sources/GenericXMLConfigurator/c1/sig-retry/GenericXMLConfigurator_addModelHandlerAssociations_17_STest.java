package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultProcessor;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests the protected {@code addModelHandlerAssociations} method of
 * {@link GenericXMLConfigurator}. The method is exercised via a
 * package‑private subclass that makes the method public. After invoking the
 * method we verify that the {@link DefaultProcessor} contains a handler for
 * {@link ModelInterpretationContext}, which is one of the associations that
 * {@code GenericXMLConfigurator} is expected to register.
 */
public class GenericXMLConfigurator_addModelHandlerAssociations_17_STest {

    /**
     * Subclass that simply exposes the protected method so that the test can
     * call it. It also provides a no‑op implementation of the abstract
     * {@code setImplicitRuleSupplier} method required by {@link GenericXMLConfigurator}.
     */
    static class ExposedGenericXMLConfigurator extends GenericXMLConfigurator {

        /** Expose the protected method for testing. */
        void exposeAddModelHandlerAssociations(DefaultProcessor dp) {
            super.addModelHandlerAssociations(dp);
        }

        /**
         * {@inheritDoc}
         * <p>
         * The concrete configurator used in the test does not need any implicit
         * rule supplier, so we simply return {@code null}. This satisfies the
         * abstract contract without affecting the behaviour under test.
         */
        @Override
        protected void setImplicitRuleSupplier(Supplier<SaxEventInterpreter> supplier) {
            // No‑op – the test does not rely on implicit rules.
        }
    }

    @Test
    public void testAddModelHandlerAssociations() throws Exception {
        // Arrange: create a processor with a minimal context
        DefaultProcessor processor = new DefaultProcessor(new ContextBase());

        // Act: invoke the protected method via the exposing subclass
        ExposedGenericXMLConfigurator configurator = new ExposedGenericXMLConfigurator();
        configurator.exposeAddModelHandlerAssociations(processor);

        // Assert: the processor must now contain a handler for ModelInterpretationContext.
        // The internal map is called "modelHandlerMap" in the current Logback source.
        Field mapField = DefaultProcessor.class.getDeclaredField("modelHandlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, ?> handlerMap = (Map<Class<?>, ?>) mapField.get(processor);

        assertNotNull("Handler map should not be null after association", handlerMap);
        assertThat("Handler map should contain a handler for ModelInterpretationContext",
                handlerMap.keySet(), hasItem(ModelInterpretationContext.class));
        // Additionally, ensure that at least one handler was registered.
        assertTrue("At least one model handler should be registered", !handlerMap.isEmpty());
    }
}
