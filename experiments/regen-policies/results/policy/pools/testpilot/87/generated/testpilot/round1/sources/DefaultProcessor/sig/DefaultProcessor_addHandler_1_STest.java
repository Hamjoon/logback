package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Unit test for {@link DefaultProcessor#addHandler(Class, ModelHandlerFactoryMethod)}.
 * The test verifies that the internal handler registry is populated with the
 * supplied model class and factory method.
 */
public class DefaultProcessor_addHandler_1_STest {

    /**
     * Simple {@link Model} implementation used only for testing.
     */
    public static class DummyModel extends NamedComponentModel {
        // No additional behaviour required.
    }

    @Test
    public void testAddHandler() throws Exception {
        // Arrange: create the processor and a dummy factory method.
        DefaultProcessor processor = new DefaultProcessor();
        ModelHandlerFactoryMethod dummyFactory = new ModelHandlerFactoryMethod() {
            @Override
            public Object createHandler(ContextAwareBase contextAware, Model model) {
                // For the purpose of this test the actual handler is irrelevant.
                return null;
            }
        };

        // Act: register the handler.
        processor.addHandler(DummyModel.class, dummyFactory);

        // Assert: use reflection to inspect the private handler map.
        Field mapField = DefaultProcessor.class.getDeclaredField("handlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> handlerMap =
                (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) mapField.get(processor);

        assertNotNull("Handler map should not be null after addHandler", handlerMap);
        assertThat("Handler map should contain the DummyModel key",
                handlerMap.keySet(), Matchers.hasItem(DummyModel.class));
        assertSame("The stored factory method must be the one that was added",
                dummyFactory, handlerMap.get(DummyModel.class));
    }
}
