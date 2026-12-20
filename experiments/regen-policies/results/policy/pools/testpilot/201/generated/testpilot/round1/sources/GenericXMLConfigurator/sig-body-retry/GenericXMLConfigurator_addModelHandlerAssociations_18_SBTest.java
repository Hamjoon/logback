package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_addModelHandlerAssociations_18_SBTest {

    /**
     * Subclass exposing the protected {@code addModelHandlerAssociations} method.
     * The abstract {@code setImplicitRuleSupplier} method is implemented with a no‑op
     * because it is not needed for this test.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op – not required for the current test scenario
        }

        void invokeAddModelHandlerAssociations(DefaultProcessor dp) {
            // call the protected method from the subclass
            super.addModelHandlerAssociations(dp);
        }
    }

    @Test
    public void testAddModelHandlerAssociations() throws Exception {
        // Arrange: create a fresh processor and verify its handler map is initially empty
        Context context = new ContextBase();
        InterpretationContext ic = new InterpretationContext(context);
        DefaultProcessor processor = new DefaultProcessor(context, ic);

        Map<Class<? extends Model>, ?> beforeMap = getHandlerMap(processor);
        assertTrue("Handler map should be empty before invocation", beforeMap.isEmpty());

        // Act: invoke the protected method via the test subclass
        TestConfigurator configurator = new TestConfigurator();
        configurator.invokeAddModelHandlerAssociations(processor);

        // Assert: the handler map must now contain at least one entry
        Map<Class<? extends Model>, ?> afterMap = getHandlerMap(processor);
        assertFalse("Handler map should contain entries after invocation", afterMap.isEmpty());

        // (Optional) verify that a concrete model class is registered.
        // The exact class may differ between Logback versions, so we only check that
        // the map is non‑empty rather than asserting a specific key.
    }

    /**
     * Uses reflection to obtain the internal handler map from {@link DefaultProcessor}.
     *
     * @param processor the processor instance
     * @return the map that stores model‑class → handler associations
     * @throws Exception if the reflective access fails
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<? extends Model>, ?> getHandlerMap(DefaultProcessor processor) throws Exception {
        // The field name in Logback's DefaultProcessor is "modelHandlerMap".
        // If the implementation changes, the test will fail, which is acceptable for this unit test.
        Field mapField = DefaultProcessor.class.getDeclaredField("modelHandlerMap");
        mapField.setAccessible(true);
        Object mapObj = mapField.get(processor);
        assertNotNull("modelHandlerMap field should not be null", mapObj);
        return (Map<Class<? extends Model>, ?>) mapObj;
    }
}
