package ch.qos.logback.core.joran;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.Model;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusUtil;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code GenericXMLConfigurator#sanityCheck(Model)} method.
 */
public class GenericXMLConfigurator_sanityCheck_17_SBTest {

    /**
     * A very small {@link Model} implementation that lets us control the
     * {@code getObject()} value (the element name) used by {@code sanityCheck}.
     */
    private static class SimpleModel implements Model {

        private final Object object;
        private ElementPath elementPath;
        private Model parent;
        private final List<Model> children = new ArrayList<>();

        SimpleModel(Object object) {
            this.object = object;
        }

        @Override
        public Object getObject() {
            return object;
        }

        @Override
        public void setObject(Object object) {
            // not needed for the test
        }

        @Override
        public ElementPath getElementPath() {
            return elementPath;
        }

        @Override
        public void setElementPath(ElementPath elementPath) {
            this.elementPath = elementPath;
        }

        @Override
        public Model getModelParent() {
            return parent;
        }

        @Override
        public void setModelParent(Model parent) {
            this.parent = parent;
        }

        @Override
        public List<Model> getModelChildren() {
            return Collections.unmodifiableList(children);
        }

        @Override
        public void addChild(Model child) {
            children.add(child);
        }

        @Override
        public void addModelChild(Model child) {
            addChild(child);
        }

        @Override
        public void setModelChildren(List<Model> children) {
            this.children.clear();
            this.children.addAll(children);
        }
    }

    /**
     * Sub‑class that makes the protected {@code sanityCheck} method visible for the test.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        @Override
        public void sanityCheck(Model topModel) {
            super.sanityCheck(topModel);
        }
    }

    @Test
    public void testSanityCheck() {
        // Arrange – a context to capture status messages
        ContextBase context = new ContextBase();

        // The configurator under test
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        configurator.setContext(context);

        // Build a model whose root element name is *not* the expected "configuration"
        SimpleModel wrongRootModel = new SimpleModel("not-" + CoreConstants.CONFIGURATION_TAG);

        // Act – invoke the method under test
        configurator.sanityCheck(wrongRootModel);

        // Assert – an ERROR status should have been added to the context
        int highestLevel = StatusUtil.getHighestLevel(context.getStatusManager());
        assertEquals(Status.ERROR, highestLevel);
    }
}
