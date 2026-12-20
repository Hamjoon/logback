package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultProcessor_addHandler_1_STest {

    /**
     * Verify that {@link DefaultProcessor#addHandler(Class, ModelHandlerFactoryMethod)} stores the
     * supplied {@code ModelHandlerFactoryMethod} for the given {@code Model} class.
     *
     * <p>The implementation of {@code DefaultProcessor} keeps the handlers in a private
     * {@code Map<Class<? extends Model>, ModelHandlerFactoryMethod>}.  Because the map is
     * private we use reflection to obtain it and assert that the entry has been added.</p>
     */
    @Test
    public void testAddHandler() throws Exception {
        // Arrange ------------------------------------------------------------
        DefaultProcessor processor = new DefaultProcessor();

        // a concrete Model class – we can reuse the existing NamedComponentModel
        Class<? extends Model> modelClass = NamedComponentModel.class;

        // a mock factory method that would normally create a handler for the model
        ModelHandlerFactoryMethod mockFactory = Mockito.mock(ModelHandlerFactoryMethod.class);

        // Act ----------------------------------------------------------------
        processor.addHandler(modelClass, mockFactory);

        // Assert -------------------------------------------------------------
        // Find the private Map field that holds the handlers.
        Field mapField = null;
        for (Field f : DefaultProcessor.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the handler map field in DefaultProcessor", mapField);
        mapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> handlerMap =
                (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) mapField.get(processor);

        // The map must contain exactly the entry we added.
        assertTrue("Handler map should contain the model class as a key", handlerMap.containsKey(modelClass));
        assertSame("The stored factory method must be the one supplied to addHandler",
                mockFactory, handlerMap.get(modelClass));
    }
}
