package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class DefaultProcessor_addAnalyser_2_STest {

    // a minimal Model subclass used for the test
    public static class DummyModel extends NamedComponentModel {
        private static final long serialVersionUID = 1L;
    }

    // a minimal ModelHandlerBase subclass – we only need an instance, no behaviour
    public static class DummyHandler extends ModelHandlerBase {
        public DummyHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for the test
        }
    }

    @Test
    public void testAddAnalyser() throws Exception {
        // arrange – create processor and a mock context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // create a supplier that returns a fresh handler each time
        Supplier<ModelHandlerBase> supplier = () -> new DummyHandler(mockContext);

        // act – register the analyser for DummyModel
        processor.addAnalyser(DummyModel.class, supplier);

        // assert – the internal analyser map must contain the entry we added
        // the map is a private field; we obtain it via reflection
        Field mapField = null;
        for (Field f : DefaultProcessor.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // we assume the first Map field is the analyser map
                mapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the analyser map field in DefaultProcessor", mapField);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> analyserMap =
                (Map<Class<? extends Model>, Supplier<ModelHandlerBase>>) mapField.get(processor);

        // the map must contain our key and the exact supplier instance we passed
        assertTrue("Analyser map should contain the DummyModel key", analyserMap.containsKey(DummyModel.class));
        assertSame("The stored supplier must be the one supplied to addAnalyser",
                supplier, analyserMap.get(DummyModel.class));
    }
}
