package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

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

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op – just satisfy the abstract contract
        }
    }

    @Test
    public void testAddAnalyser() throws Exception {
        // arrange
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // DefaultProcessor requires a Context and a ModelInterpretationContext
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // (optional) ensure the processor has the correct context – it is already set via the constructor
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
