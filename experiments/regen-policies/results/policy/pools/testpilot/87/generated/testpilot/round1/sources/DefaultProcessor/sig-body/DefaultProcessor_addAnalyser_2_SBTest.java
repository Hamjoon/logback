package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class DefaultProcessor_addAnalyser_2_SBTest {

    // a minimal concrete Model implementation for testing
    static class DummyModel extends Model {
        // Model is abstract; no additional behaviour needed for this test
    }

    @Test
    public void testAddAnalyser() throws Exception {
        // arrange
        DefaultProcessor processor = new DefaultProcessor();
        // (optional) set a dummy context if the processor expects one
        processor.setContext(Mockito.mock(Context.class));

        Supplier<ModelHandlerBase> analyserSupplier = () -> Mockito.mock(ModelHandlerBase.class);

        // act
        processor.addAnalyser(DummyModel.class, analyserSupplier);

        // assert – use reflection to inspect the private map
        Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToDependencyAnalyserMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map =
                (Map<Class<? extends Model>, Supplier<ModelHandlerBase>>) mapField.get(processor);

        assertNotNull("Internal map should not be null", map);
        assertTrue("Map should contain the DummyModel key", map.containsKey(DummyModel.class));

        Supplier<ModelHandlerBase> storedSupplier = map.get(DummyModel.class);
        assertSame("Stored supplier should be the same instance that was supplied",
                analyserSupplier, storedSupplier);

        // additionally verify that the supplier returns a mock ModelHandlerBase
        ModelHandlerBase handler = storedSupplier.get();
        assertNotNull("Supplier should return a non‑null ModelHandlerBase", handler);
        // the returned handler is a Mockito mock, so we can verify its type
        assertTrue("Returned handler should be a mock of ModelHandlerBase",
                Mockito.mockingDetails(handler).isMock());
    }
}
