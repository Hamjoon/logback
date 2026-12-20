package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultProcessor;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.lang.reflect.Field;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class GenericXMLConfigurator_addModelHandlerAssociations_18_SBTest {

    /**
     * Subclass that exposes the protected {@code addModelHandlerAssociations}
     * method as a public one for testing purposes.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        void invokeAddModelHandlerAssociations(DefaultProcessor dp) {
            addModelHandlerAssociations(dp);
        }
    }

    @Test
    public void testAddModelHandlerAssociations() throws Exception {
        // Prepare a processor with a fresh context
        DefaultProcessor processor = new DefaultProcessor();
        processor.setContext(new ContextBase());

        // Access the internal map that holds model‑class → handler associations
        Field mapField = DefaultProcessor.class.getDeclaredField("modelHandlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> handlerMap = (Map<Class<?>, Object>) mapField.get(processor);

        int sizeBefore = handlerMap.size();

        // Invoke the method under test
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        configurator.setContext(new ContextBase());
        configurator.invokeAddModelHandlerAssociations(processor);

        int sizeAfter = handlerMap.size();

        // Verify that at least one new association has been added
        assertThat("Handler map should grow after adding associations", sizeAfter, greaterThan(sizeBefore));

        // Verify that a handler for ModelInterpretationContext has been registered
        assertThat("Handler map should contain ModelInterpretationContext key",
                handlerMap.keySet(), hasItem(ModelInterpretationContext.class));
    }
}
