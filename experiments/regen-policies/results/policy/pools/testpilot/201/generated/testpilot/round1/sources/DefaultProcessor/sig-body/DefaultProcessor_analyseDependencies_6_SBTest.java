package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class DefaultProcessor_analyseDependencies_6_SBTest {

    /**
     * A thin subclass that exposes the protected {@code analyseDependencies} method
     * and records calls to the analyser handling hooks.
     */
    private static class TestProcessor extends DefaultProcessor {

        final List<Model> handled = new ArrayList<>();
        final List<Model> postHandled = new ArrayList<>();

        /** expose the protected method */
        void invokeAnalyseDependencies(Model model) {
            super.analyseDependencies(model);
        }

        @Override
        protected void callAnalyserHandleOnModel(Model model, ModelHandlerBase analyser) {
            handled.add(model);
        }

        @Override
        protected void callAnalyserPostHandleOnModel(Model model, ModelHandlerBase analyser) {
            postHandled.add(model);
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
        TestProcessor processor = new TestProcessor();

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
        assertEquals("Handle should be invoked exactly once", 1, processor.handled.size());
        assertSame("Handled model must be the root", root, processor.handled.get(0));

        assertEquals("Post‑handle should be invoked exactly once", 1, processor.postHandled.size());
        assertSame("Post‑handled model must be the root", root, processor.postHandled.get(0));
    }
}
