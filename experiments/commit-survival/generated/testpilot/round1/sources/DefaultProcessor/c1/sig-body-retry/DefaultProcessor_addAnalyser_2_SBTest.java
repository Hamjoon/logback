package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class DefaultProcessor_addAnalyser_2_SBTest {

    // a simple concrete Model subclass for testing
    public static class DummyModel extends NamedComponentModel {
        private static final long serialVersionUID = 1L;
    }

    @Test
    public void testAddAnalyser() throws Exception {
        // arrange
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> analyserSupplier = Mockito.mock(Supplier.class);
        ModelHandlerBase mockHandler = Mockito.mock(ModelHandlerBase.class);
        Mockito.when(analyserSupplier.get()).thenReturn(mockHandler);

        // act
        processor.addAnalyser(DummyModel.class, analyserSupplier);

        // assert – use reflection to inspect the private map
        Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToDependencyAnalyserMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map =
                (Map<Class<? extends Model>, Supplier<ModelHandlerBase>>) mapField.get(processor);

        assertNotNull("The internal map should not be null", map);
        assertTrue("Map should contain the DummyModel key", map.containsKey(DummyModel.class));

        Supplier<ModelHandlerBase> storedSupplier = map.get(DummyModel.class);
        assertSame("Stored supplier should be the same instance that was supplied",
                analyserSupplier, storedSupplier);

        // also verify that the supplier returns the expected handler
        ModelHandlerBase returnedHandler = storedSupplier.get();
        assertSame("Supplier should return the mock handler", mockHandler, returnedHandler);
    }
}
