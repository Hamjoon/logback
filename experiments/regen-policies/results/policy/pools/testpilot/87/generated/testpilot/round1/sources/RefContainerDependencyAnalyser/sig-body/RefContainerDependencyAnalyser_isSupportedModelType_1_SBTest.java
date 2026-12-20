package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the protected {@code isSupportedModelType(Model)} method of
 * {@link RefContainerDependencyAnalyser}.
 */
public class RefContainerDependencyAnalyser_isSupportedModelType_1_SBTest {

    /** Simple {@link Model} implementation used for the “supported” case. */
    public static class DummyModel implements Model {
        private String name;
        private List<Model> children = new ArrayList<>();
        private Model parent;
        private Context context;

        @Override public String getModelName() { return name; }
        @Override public void setModelName(String name) { this.name = name; }

        @Override public List<Model> getChildren() { return children; }
        @Override public void addChild(Model child) { children.add(child); }

        @Override public Model getParent() { return parent; }
        @Override public void setParent(Model parent) { this.parent = parent; }

        @Override public Context getContext() { return context; }
        @Override public void setContext(Context context) { this.context = context; }
    }

    /** Simple {@link Model} implementation used for the “unsupported” case. */
    public static class OtherModel implements Model {
        private String name;
        private List<Model> children = new ArrayList<>();
        private Model parent;
        private Context context;

        @Override public String getModelName() { return name; }
        @Override public void setModelName(String name) { this.name = name; }

        @Override public List<Model> getChildren() { return children; }
        @Override public void addChild(Model child) { children.add(child); }

        @Override public Model getParent() { return parent; }
        @Override public void setParent(Model parent) { this.parent = parent; }

        @Override public Context getContext() { return context; }
        @Override public void setContext(Context context) { this.context = context; }
    }

    /**
     * Concrete subclass that exposes the protected {@code isSupportedModelType} method
     * and captures any error message produced by {@code addError}.
     */
    public static class TestAnalyser extends RefContainerDependencyAnalyser {
        private String lastErrorMessage = null;

        public TestAnalyser(Context context) {
            // The super‑constructor expects the Context and the model class it supports.
            super(context, DummyModel.class);
        }

        /** Expose the protected method for the test. */
        public boolean isSupported(Model model) {
            return super.isSupportedModelType(model);
        }

        /** Retrieve the last error message recorded via {@code addError}. */
        public String getLastErrorMessage() {
            return lastErrorMessage;
        }

        /** Capture error messages instead of delegating to the real logging infrastructure. */
        @Override
        protected void addError(String msg) {
            this.lastErrorMessage = msg;
        }

        /** The abstract {@code process} method is not needed for this test. */
        @Override
        protected void process(Model model) {
            // no‑op
        }
    }

    @Test
    public void testIsSupportedModelType() {
        // Arrange
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        TestAnalyser analyser = new TestAnalyser(mockContext);
        DummyModel supported = new DummyModel();
        OtherModel unsupported = new OtherModel();

        // Act & Assert – supported model
        assertTrue("Expected supported model to be accepted", analyser.isSupported(supported));
        assertNull("No error should be recorded for a supported model", analyser.getLastErrorMessage());

        // Act & Assert – unsupported model
        assertFalse("Expected unsupported model to be rejected", analyser.isSupported(unsupported));
        String expectedMessage = "This handler can only handle models of type " + DummyModel.class.getName();
        assertEquals("Error message should mention the required model type", expectedMessage,
                analyser.getLastErrorMessage());
    }
}
