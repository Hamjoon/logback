package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerBase;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Tests the protected {@code analyseDependencies} method of {@link DefaultProcessor}.
 */
public class DefaultProcessor_analyseDependencies_6_SBTest {

    /**
     * Simple concrete {@link Model} implementation used for the test.
     */
    private static class TestModel extends Model {
        private final List<Model> subModels = new ArrayList<>();
        private boolean skipped = false;
        private String modelName;
        private Model parent;

        public List<Model> getSubModels() {
            return subModels;
        }

        public void addSubModel(Model m) {
            subModels.add(m);
        }

        public boolean isSkipped() {
            return skipped;
        }

        public void setSkipped(boolean skipped) {
            this.skipped = skipped;
        }

        public String getModelName() {
            return modelName;
        }

        public void setModelName(String name) {
            this.modelName = name;
        }

        public Model getParent() {
            return parent;
        }

        public void setParent(Model parent) {
            this.parent = parent;
        }
    }

    /**
     * Subclass of {@link DefaultProcessor} that exposes the protected
     * {@code analyseDependencies} method for testing.
     */
    private static class TestProcessor extends DefaultProcessor {
        TestProcessor(Context context, ModelInterpretationContext mic) {
            super(context, mic);
        }

        public void callAnalyseDependencies(Model model) {
            super.analyseDependencies(model);
        }
    }

    @Test
    public void testAnalyseDependencies() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mocks required by DefaultProcessor
        Context contextMock = Mockito.mock(Context.class);
        ModelInterpretationContext micMock = Mockito.mock(ModelInterpretationContext.class);

        // mock analyser (ModelHandlerBase)
        ModelHandlerBase analyserMock = Mockito.mock(ModelHandlerBase.class);

        // create processor with the required constructor arguments
        TestProcessor processor = new TestProcessor(contextMock, micMock);

        // inject a map that returns the mock analyser for TestModel
        Field mapField = DefaultProcessor.class.getDeclaredField("modelClassToDependencyAnalyserMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<? extends Model>, Supplier<ModelHandlerBase>> map =
                (Map<Class<? extends Model>, Supplier<ModelHandlerBase>>) mapField.get(processor);
        if (map == null) {
            map = new HashMap<>();
        }
        map.put(TestModel.class, () -> analyserMock);
        mapField.set(processor, map);

        // build a parent model with a single child model
        TestModel child = new TestModel();
        child.setModelName("child");
        TestModel parent = new TestModel();
        parent.setModelName("parent");
        parent.addSubModel(child);

        // ----- act -----------------------------------------------------------
        processor.callAnalyseDependencies(parent);

        // ----- assert ---------------------------------------------------------
        // verify the order of calls: handle(parent) -> handle(child) -> postHandle(child) -> postHandle(parent)
        InOrder inOrder = Mockito.inOrder(analyserMock);
        inOrder.verify(analyserMock).handle(micMock, parent);
        inOrder.verify(analyserMock).handle(micMock, child);
        inOrder.verify(analyserMock).postHandle(micMock, child);
        inOrder.verify(analyserMock).postHandle(micMock, parent);
        // ensure no other interactions
        Mockito.verifyNoMoreInteractions(analyserMock);
    }
}
