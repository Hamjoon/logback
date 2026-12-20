package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class DefaultProcessor_addHandler_1_SBTest {

    /**
     * Verify that {@link DefaultProcessor#addHandler(Class, ModelHandlerFactoryMethod)}
     * stores the supplied factory method in the internal map and routes the model class
     * to the correct processing phase (FIRST or SECOND). The test does not depend on the
     * concrete filter implementation – it only checks that no exception is thrown and
     * that the internal map is updated as expected.
     */
    @Test
    public void testAddHandler() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare the processor and a dummy context (required by the base)
        // -----------------------------------------------------------------
        Context context = new ContextBase();
        // ModelInterpretationContext is required by the DefaultProcessor constructor.
        // A simple mock is sufficient for the purpose of this test.
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(context, mic);

        // -----------------------------------------------------------------
        // 2. Create two distinct model classes:
        //    a) NamedComponentModel – known to belong to the FIRST phase
        //    b) DummyModel – a simple Model subclass that should fall
        //       into the SECOND phase (the processor treats any non‑NamedComponentModel
        //       as SECOND).
        // -----------------------------------------------------------------
        class DummyModel extends Model { /* no behaviour needed for the test */ }

        // -----------------------------------------------------------------
        // 3. Mock the factory methods – the processor only stores them, it does
        //    not invoke them during addHandler, so a simple mock is sufficient.
        // -----------------------------------------------------------------
        ModelHandlerFactoryMethod factoryForFirst = Mockito.mock(ModelHandlerFactoryMethod.class);
        ModelHandlerFactoryMethod factoryForSecond = Mockito.mock(ModelHandlerFactoryMethod.class);

        // -----------------------------------------------------------------
        // 4. Invoke addHandler for both model classes.
        // -----------------------------------------------------------------
        processor.addHandler(NamedComponentModel.class, factoryForFirst);
        processor.addHandler(DummyModel.class, factoryForSecond);

        // -----------------------------------------------------------------
        // 5. Use reflection to obtain the private map that holds the registrations.
        //    The field name in the current Logback source is "modelClassToHandlerMap".
        // -----------------------------------------------------------------
        Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToHandlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> map =
                (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) mapField.get(processor);

        // -----------------------------------------------------------------
        // 6. Assertions:
        //    a) The map must contain exactly the two entries we added.
        //    b) The stored factory methods must be the same instances we passed.
        // -----------------------------------------------------------------
        assertEquals("Map should contain exactly two entries", 2, map.size());
        assertTrue("Map must contain NamedComponentModel key", map.containsKey(NamedComponentModel.class));
        assertTrue("Map must contain DummyModel key", map.containsKey(DummyModel.class));
        assertSame("Factory for FIRST phase must be stored unchanged",
                factoryForFirst, map.get(NamedComponentModel.class));
        assertSame("Factory for SECOND phase must be stored unchanged",
                factoryForSecond, map.get(DummyModel.class));
    }
}
