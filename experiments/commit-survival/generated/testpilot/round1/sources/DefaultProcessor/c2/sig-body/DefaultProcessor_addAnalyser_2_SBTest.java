package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;
import static org.junit.Assert.*;

public class DefaultProcessor_addAnalyser_2_SBTest {

    // a simple concrete Model subclass for the test
    public static class DummyModel extends NamedComponentModel {
        private static final long serialVersionUID = 1L;
    }

    // a simple concrete ModelHandlerBase subclass for the test
    public static class DummyHandler extends ModelHandlerBase {
        public DummyHandler(Context context) {
            super(context);
        }
    }

    @Test
    public void testAddAnalyser() throws Exception {
        // arrange
        DefaultProcessor processor = new DefaultProcessor();
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        // DefaultProcessor expects a context; set it via reflection if needed
        // (most implementations extend ContextAwareBase, which has a setContext method)
        if (processor instanceof ContextAwareBase) {
            ((ContextAwareBase) processor).setContext(mockContext);
        }

        Supplier<ModelHandlerBase> supplier = () -> new DummyHandler(mockContext);

        // act
        processor.addAnalyser(DummyModel.class, supplier);

        // assert – use reflection to inspect the private map
        Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToDependencyAnalyserMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map =
                (Map<Class<? extends Model>, Supplier<ModelHandlerBase>>) mapField.get(processor);

        assertNotNull("The internal map should not be null", map);
        assertTrue("The map should contain the DummyModel key", map.containsKey(DummyModel.class));

        Supplier<ModelHandlerBase> storedSupplier = map.get(DummyModel.class);
        assertNotNull("The stored supplier should not be null", storedSupplier);

        ModelHandlerBase handler = storedSupplier.get();
        assertNotNull("The handler produced by the supplier should not be null", handler);
        assertTrue("The handler should be an instance of DummyHandler", handler instanceof DummyHandler);
    }
}
