package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;
import java.util.function.Supplier;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code analyseDependencies(Model)} method of {@link DefaultProcessor}.
 * The test creates a small model tree (root → child) and verifies that the analyser
 * handle/post‑handle callbacks are invoked in the correct order.
 */
public class DefaultProcessor_analyseDependencies_6_SBTest {

    /**
     * A thin subclass of {@link DefaultProcessor} that exposes the protected
     * {@code analyseDependencies} method and records calls to the analyser callbacks.
     */
    private static class TestProcessor extends DefaultProcessor {

        /** records the sequence of callback invocations */
        final List<String> callLog = new ArrayList<>();

        /** expose the protected method for the test */
        void runAnalyse(Model model) {
            super.analyseDependencies(model);
        }

        /** create a processor with dummy Context & ModelInterpretationContext */
        TestProcessor() {
            super(Mockito.mock(Context.class), Mockito.mock(ModelInterpretationContext.class));
        }

        // The signatures of the two hook methods in DefaultProcessor are:
        //   protected void callAnalyserHandleOnModel(Model model, ModelHandlerBase analyser)
        //   protected void callAnalyserPostHandleOnModel(Model model, ModelHandlerBase analyser)
        // If the signatures differ in the actual Logback version, simply remove the @Override
        // annotation – the methods will still be invoked via dynamic dispatch.
        @Override
        protected void callAnalyserHandleOnModel(Model model, ModelHandlerBase analyser) {
            callLog.add("handle:" + model.getClass().getSimpleName());
            // deliberately do NOT invoke the real analyser to keep the test pure
        }

        @Override
        protected void callAnalyserPostHandleOnModel(Model model, ModelHandlerBase analyser) {
            callLog.add("postHandle:" + model.getClass().getSimpleName());
        }
    }

    @Test
    public void testAnalyseDependencies() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a tiny model tree: root → child (both not skipped)
        // -----------------------------------------------------------------
        NamedComponentModel root = new NamedComponentModel();
        root.setName("root");
        root.setSkip(false);               // <-- correct method name

        NamedComponentModel child = new NamedComponentModel();
        child.setName("child");
        child.setSkip(false);              // <-- correct method name

        // add child to root – NamedComponentModel provides addSubModel()
        root.addSubModel(child);

        // -----------------------------------------------------------------
        // 2. Prepare a mock analyser and inject it into the processor's map
        // -----------------------------------------------------------------
        ModelHandlerBase mockAnalyser = Mockito.mock(ModelHandlerBase.class);
        Supplier<ModelHandlerBase> analyserSupplier = () -> mockAnalyser;

        TestProcessor processor = new TestProcessor();

        // The map is a protected field named 'modelClassToDependencyAnalyserMap'.
        // Use reflection to set it up.
        Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToDependencyAnalyserMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map =
                (Map<Class<? extends Model>, Supplier<ModelHandlerBase>>) mapField.get(processor);
        if (map == null) {
            map = new HashMap<>();
            mapField.set(processor, map);
        }
        map.put(NamedComponentModel.class, analyserSupplier);

        // -----------------------------------------------------------------
        // 3. Run the analysis
        // -----------------------------------------------------------------
        processor.runAnalyse(root);

        // -----------------------------------------------------------------
        // 4. Verify the order of callbacks
        // -----------------------------------------------------------------
        List<String> expected = Arrays.asList(
                "handle:NamedComponentModel",          // handle root
                "handle:NamedComponentModel",          // handle child
                "postHandle:NamedComponentModel",      // post‑handle child
                "postHandle:NamedComponentModel"       // post‑handle root
        );
        assertThat("Callback order is incorrect", processor.callLog,
                Matchers.contains(expected.toArray()));
    }
}
