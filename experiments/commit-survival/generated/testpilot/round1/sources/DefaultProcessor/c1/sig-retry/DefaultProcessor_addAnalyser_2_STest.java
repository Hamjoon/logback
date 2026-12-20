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

    @Test
    public void testAddAnalyser() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create the required Logback context objects and a mock analyser
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // DefaultProcessor needs a Context and a ModelInterpretationContext in its ctor
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // The analyser that will be returned by the supplier
        ModelHandlerBase mockAnalyser = Mockito.mock(ModelHandlerBase.class);
        Supplier<ModelHandlerBase> supplier = () -> mockAnalyser;

        // ------------------------------------------------------------
        // Act – register the analyser for a concrete Model class
        // ------------------------------------------------------------
        processor.addAnalyser(NamedComponentModel.class, supplier);

        // ------------------------------------------------------------
        // Assert – the internal analyser map must contain the entry we just added
        // ------------------------------------------------------------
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

        // ------------------------------------------------------------
        // Additionally verify that the supplier is used when the processor handles a model
        // ------------------------------------------------------------
        NamedComponentModel model = new NamedComponentModel();

        // The public API of DefaultProcessor is processModel(ModelInterpretationContext, Model)
        processor.processModel(mockMic, model);

        // The mock analyser should have been invoked exactly once with the MIC and the model instance
        Mockito.verify(mockAnalyser, Mockito.times(1)).handle(mockMic, model);
    }
}
