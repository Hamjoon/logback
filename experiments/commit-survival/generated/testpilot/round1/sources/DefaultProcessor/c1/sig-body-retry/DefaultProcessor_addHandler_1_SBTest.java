package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link DefaultProcessor#addHandler(Class, ModelHandlerFactoryMethod)}.
 *
 * The original test tried to mock internal filter classes that are not visible.
 * This version verifies the essential contract of {@code addHandler}:
 * that the supplied handler is stored in the processor's internal map.
 */
public class DefaultProcessor_addHandler_1_SBTest {

    // simple dummy model classes
    public static class DummyModelFirst extends NamedComponentModel { }
    public static class DummyModelSecond extends NamedComponentModel { }

    @Test
    public void testAddHandlerStoresHandler() throws Exception {
        // -----------------------------------------------------------------
        // Mocks for the required constructor arguments of DefaultProcessor
        // -----------------------------------------------------------------
        Context contextMock = Mockito.mock(Context.class);
        ModelInterpretationContext micMock = Mockito.mock(ModelInterpretationContext.class);

        // -----------------------------------------------------------------
        // Create a real processor instance
        // -----------------------------------------------------------------
        DefaultProcessor processor = new DefaultProcessor(contextMock, micMock);

        // -----------------------------------------------------------------
        // Mock a handler factory method that will be stored
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        ModelHandlerFactoryMethod factoryMock = Mockito.mock(ModelHandlerFactoryMethod.class);

        // -----------------------------------------------------------------
        // Invoke the method under test for both dummy model classes
        // -----------------------------------------------------------------
        processor.addHandler(DummyModelFirst.class, factoryMock);
        processor.addHandler(DummyModelSecond.class, factoryMock);

        // -----------------------------------------------------------------
        // Verify that the internal map now contains the two entries
        // -----------------------------------------------------------------
        Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToHandlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> internalMap =
                (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) mapField.get(processor);

        assertThat(internalMap.keySet(), Matchers.containsInAnyOrder(
                DummyModelFirst.class, DummyModelSecond.class));
        assertSame(factoryMock, internalMap.get(DummyModelFirst.class));
        assertSame(factoryMock, internalMap.get(DummyModelSecond.class));
    }
}
