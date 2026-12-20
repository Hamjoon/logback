package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.NamedComponentModel;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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

        @Override
        public List<Model> getSubModels() {
            return subModels;
        }

        public void addSubModel(Model m) {
            subModels.add(m);
        }

        @Override
        public boolean isSkipped() {
            return skipped;
        }

        @Override
        public void setSkipped(boolean skipped) {
            this.skipped = skipped;
        }

        @Override
        public String getModelName() {
            return modelName;
        }

        @Override
        public void setModelName(String name) {
            this.modelName = name;
        }

        @Override
        public Model getParent() {
            return parent;
        }

        @Override
        public void setParent(Model parent) {
            this.parent = parent;
        }
    }

    /**
     * Subclass of {@link DefaultProcessor} that exposes the protected
     * {@code analyseDependencies} method for testing.
     */
    private static class TestProcessor extends DefaultProcessor {
        public void callAnalyseDependencies(Model model) {
            super.analyseDependencies(model);
        }
    }

    @Test
    public void testAnalyseDependencies() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a mock analyser (ModelHandlerBase)
        ModelHandlerBase analyserMock = Mockito.mock(ModelHandlerBase.class);

        // create a processor and inject a map that returns the mock analyser
        TestProcessor processor = new TestProcessor();

        // the map is a protected field in DefaultProcessor; set it via reflection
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
        inOrder.verify(analyserMock).handle(parent);
        inOrder.verify(analyserMock).handle(child);
        inOrder.verify(analyserMock).postHandle(child);
        inOrder.verify(analyserMock).postHandle(parent);
        // ensure no other interactions
        Mockito.verifyNoMoreInteractions(analyserMock);
    }
}
