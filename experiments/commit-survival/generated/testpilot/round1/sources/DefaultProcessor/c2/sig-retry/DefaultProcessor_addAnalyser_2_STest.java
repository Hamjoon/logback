package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class DefaultProcessor_addAnalyser_2_STest {

    @Test
    public void testAddAnalyser() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a DefaultProcessor with the required constructor args
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);
        DefaultProcessor processor = new DefaultProcessor(mockContext, mockMic);

        // -----------------------------------------------------------------
        // Dummy model class (must extend Model – we use NamedComponentModel)
        // -----------------------------------------------------------------
        class DummyModel extends NamedComponentModel {
            private static final long serialVersionUID = 1L;
        }

        // -----------------------------------------------------------------
        // Dummy handler that records whether its handle() method was called
        // -----------------------------------------------------------------
        class DummyHandler extends ModelHandlerBase {
            boolean handled = false;

            @Override
            public void handle(ModelInterpretationContext mic, Model model) {
                handled = true;
            }
        }

        DummyHandler dummyHandler = new DummyHandler();
        Supplier<ModelHandlerBase> supplier = () -> dummyHandler;

        // -----------------------------------------------------------------
        // Act – register the analyser for DummyModel
        // -----------------------------------------------------------------
        processor.addAnalyser(DummyModel.class, supplier);

        // -----------------------------------------------------------------
        // Assert – the internal analyser map contains the entry we added
        // -----------------------------------------------------------------
        Field mapField = DefaultProcessor.class.getDeclaredField("analyserMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> analyserMap =
                (Map<Class<? extends Model>, Supplier<ModelHandlerBase>>) mapField.get(processor);

        assertNotNull("Analyser map should not be null", analyserMap);
        assertTrue("Analyser map should contain the DummyModel key", analyserMap.containsKey(DummyModel.class));
        assertSame("The stored supplier should be the one we supplied", supplier, analyserMap.get(DummyModel.class));

        // -----------------------------------------------------------------
        // Act – invoke processing of a DummyModel instance
        // -----------------------------------------------------------------
        DummyModel dummyModelInstance = new DummyModel();

        // DefaultProcessor exposes a public `process(Model)` method; use reflection
        // in case the method name changes in future versions.
        Method processMethod = DefaultProcessor.class.getMethod("process", Model.class);
        processMethod.invoke(processor, dummyModelInstance);

        // -----------------------------------------------------------------
        // Assert – the dummy handler's handle() method was called
        // -----------------------------------------------------------------
        assertTrue("The dummy handler should have been invoked during processing", dummyHandler.handled);
    }
}
