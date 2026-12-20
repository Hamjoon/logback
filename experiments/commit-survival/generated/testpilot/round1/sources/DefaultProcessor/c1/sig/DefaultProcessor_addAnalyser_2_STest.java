package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class DefaultProcessor_addAnalyser_2_STest {

    @Test
    public void testAddAnalyser() throws Exception {
        // Arrange – create a processor and a mock analyser
        DefaultProcessor processor = new DefaultProcessor();
        ModelHandlerBase mockAnalyser = Mockito.mock(ModelHandlerBase.class);
        Supplier<ModelHandlerBase> supplier = () -> mockAnalyser;

        // Act – register the analyser for a concrete Model class
        processor.addAnalyser(NamedComponentModel.class, supplier);

        // Assert – the internal analyser map must contain the entry we just added
        Field mapField = DefaultProcessor.class.getDeclaredField("analyserMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> analyserMap =
                (Map<Class<? extends Model>, Supplier<ModelHandlerBase>>) mapField.get(processor);

        assertNotNull("Analyser map should not be null", analyserMap);
        assertTrue("Analyser map should contain the key for NamedComponentModel",
                analyserMap.containsKey(NamedComponentModel.class));
        assertSame("The stored supplier must be the one we supplied",
                supplier, analyserMap.get(NamedComponentModel.class));

        // Additionally verify that the supplier is used when the processor handles a model
        // (this uses the public API of DefaultProcessor)
        NamedComponentModel model = new NamedComponentModel();
        processor.processModel(model); // method name is public in DefaultProcessor

        // The mock analyser should have been invoked exactly once with the model instance
        Mockito.verify(mockAnalyser, Mockito.times(1)).handle(model);
    }
}
