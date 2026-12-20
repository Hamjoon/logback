package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class DefaultProcessor_addAnalyser_2_SBTest {

    // a minimal concrete Model implementation for the test
    public static class DummyModel extends Model {
        // Model is abstract; we only need a concrete class.
    }

    // a minimal concrete ModelHandlerBase implementation for the test
    public static class DummyHandler extends ModelHandlerBase {
        public DummyHandler(Context context) {
            super(context);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op for test purposes
        }
    }

    @Test
    public void testAddAnalyser() throws Exception {
        // Arrange
        Context contextMock = Mockito.mock(Context.class);
        ModelInterpretationContext micMock = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(contextMock, micMock);

        Supplier<ModelHandlerBase> firstSupplier = () -> new DummyHandler(Mockito.mock(Context.class));
        Supplier<ModelHandlerBase> secondSupplier = () -> new DummyHandler(Mockito.mock(Context.class));

        // Use reflection to obtain the private map that stores the analysers
        Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToDependencyAnalyserMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> analyserMap =
                (Map<Class<? extends Model>, Supplier<ModelHandlerBase>>) mapField.get(processor);

        // Ensure the map starts empty
        assertTrue("Map should be empty before any call to addAnalyser", analyserMap.isEmpty());

        // Act – first addition
        processor.addAnalyser(DummyModel.class, firstSupplier);

        // Assert – map contains the entry with the first supplier
        assertEquals("Map should contain exactly one entry after first addAnalyser", 1, analyserMap.size());
        assertTrue("Map should contain the DummyModel key", analyserMap.containsKey(DummyModel.class));
        assertSame("Supplier stored should be the firstSupplier", firstSupplier, analyserMap.get(DummyModel.class));

        // Act – second addition with the same key (should replace the previous supplier)
        processor.addAnalyser(DummyModel.class, secondSupplier);

        // Assert – map still has one entry but now points to the second supplier
        assertEquals("Map should still contain exactly one entry after replacement", 1, analyserMap.size());
        assertSame("Supplier stored should be replaced by secondSupplier", secondSupplier, analyserMap.get(DummyModel.class));
    }
}
