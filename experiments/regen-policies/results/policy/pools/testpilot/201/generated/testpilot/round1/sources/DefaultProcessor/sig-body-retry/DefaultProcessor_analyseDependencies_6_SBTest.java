package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class DefaultProcessor_analyseDependencies_6_SBTest {

    /**
     * A thin subclass that only exposes the protected {@code analyseDependencies}
     * method. No behaviour is overridden – we rely on the real {@link DefaultProcessor}
     * implementation and verify interactions with the supplied analyser.
     */
    private static class TestProcessor extends DefaultProcessor {

        TestProcessor(Context context, ModelInterpretationContext mic) {
            super(context, mic);
        }

        /** expose the protected method */
        void invokeAnalyseDependencies(Model model) {
            super.analyseDependencies(model);
        }
    }

    @Test
    public void testAnalyseDependencies() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a root model (not skipped) with a single child
        // that is marked as skipped.
        // -----------------------------------------------------------------
        Model root = Mockito.mock(Model.class);
        Model child = Mockito.mock(Model.class);

        // root is not skipped and has one sub‑model (the child)
        Mockito.when(root.isSkipped()).thenReturn(false);
        Mockito.when(root.getSubModels()).thenReturn(List.of(child));

        // child is skipped and has no sub‑models
        Mockito.when(child.isSkipped()).thenReturn(true);
        Mockito.when(child.getSubModels()).thenReturn(List.of());

        // -----------------------------------------------------------------
        // Arrange – create a mock analyser that will be supplied for both
        // model classes.
        // -----------------------------------------------------------------
        ModelHandlerBase analyserMock = Mockito.mock(ModelHandlerBase.class);
        Supplier<ModelHandlerBase> analyserSupplier = () -> analyserMock;

        // -----------------------------------------------------------------
        // Arrange – instantiate the test processor and inject the analyser map.
        // -----------------------------------------------------------------
        Context contextMock = Mockito.mock(Context.class);
        ModelInterpretationContext micMock = Mockito.mock(ModelInterpretationContext.class);
        TestProcessor processor = new TestProcessor(contextMock, micMock);

        // The field in DefaultProcessor is named
        //   Map<Class<?>, Supplier<ModelHandlerBase>> modelClassToDependencyAnalyserMap
        // Use reflection to obtain and populate it.
        Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToDependencyAnalyserMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Supplier<ModelHandlerBase>> analyserMap =
                (Map<Class<?>, Supplier<ModelHandlerBase>>) mapField.get(processor);
        if (analyserMap == null) {
            analyserMap = new HashMap<>();
            mapField.set(processor, analyserMap);
        }
        analyserMap.put(root.getClass(), analyserSupplier);
        analyserMap.put(child.getClass(), analyserSupplier); // optional – child is skipped

        // -----------------------------------------------------------------
        // Act – invoke the protected analyseDependencies logic.
        // -----------------------------------------------------------------
        processor.invokeAnalyseDependencies(root);

        // -----------------------------------------------------------------
        // Assert – the analyser should be called only for the non‑skipped root.
        // -----------------------------------------------------------------
        Mockito.verify(analyserMock, Mockito.times(1)).handle(root);
        Mockito.verify(analyserMock, Mockito.times(1)).postHandle(root);
        // No other interactions (i.e. child must not be handled)
        Mockito.verifyNoMoreInteractions(analyserMock);
    }
}
