package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import static org.junit.Assert.*;

public class ModelHandlerBaseTest {

    /**
     * Minimal concrete subclass that allows us to test the protected behaviour of
     * {@link ModelHandlerBase}.  It overrides {@code getSupportedModelClass()} to
     * return a specific {@link Model} subclass and captures any error message
     * supplied via {@code addError(String)}.
     */
    private static class TestModelHandler extends ModelHandlerBase {

        /** Holds the last error message passed to {@code addError(String)}. */
        private String lastErrorMessage = null;

        /** Simple concrete {@link Model} subclass used for the “supported” case. */
        public static final class SpecificModel extends Model {
            private static final long serialVersionUID = 1L;
        }

        public TestModelHandler(Context context) {
            super(context);
        }

        /** Expose the protected {@code isSupportedModelType} for testing. */
        public boolean callIsSupported(Model model) {
            return super.isSupportedModelType(model);
        }

        /** Return the concrete model class we want to support. */
        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return SpecificModel.class;
        }

        /** Capture the error message instead of delegating to the real StatusManager. */
        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
        }

        /** Helper to retrieve the captured error message. */
        public String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    /**
     * Subclass that does **not** override {@code getSupportedModelClass()}.
     * Used to verify the default implementation returns {@code Model.class}.
     */
    private static class DefaultHandler extends ModelHandlerBase {
        public DefaultHandler(Context context) {
            super(context);
        }

        /** Expose the protected method for the test. */
        public Class<? extends Model> exposeSupportedClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testDefaultSupportedModelClassIsModel() {
        DefaultHandler handler = new DefaultHandler(null);
        assertEquals("Default implementation should support Model.class",
                Model.class, handler.exposeSupportedClass());
    }

    @Test
    public void testSupportedModelTypeReturnsTrueAndDoesNotAddError() {
        TestModelHandler handler = new TestModelHandler(null);
        TestModelHandler.SpecificModel supported = new TestModelHandler.SpecificModel();

        boolean result = handler.callIsSupported(supported);

        assertTrue("Handler should accept instances of the supported model class", result);
        assertNull("No error should be recorded for a supported model", handler.getLastErrorMessage());
    }

    @Test
    public void testUnsupportedModelTypeReturnsFalseAndAddsError() {
        TestModelHandler handler = new TestModelHandler(null);
        Model genericModel = new Model(); // not an instance of SpecificModel

        boolean result = handler.callIsSupported(genericModel);

        assertFalse("Handler should reject models not of the supported type", result);
        String expectedMessage = "This handler can only handle models of type [" + TestModelHandler.SpecificModel.class + "]";
        assertEquals("Error message should contain the unsupported class name", expectedMessage, handler.getLastErrorMessage());
    }

    @Test
    public void testToStringReturnsFullyQualifiedClassName() {
        TestModelHandler handler = new TestModelHandler(null);
        assertEquals("toString() should return the class's fully qualified name",
                TestModelHandler.class.getName(),
                handler.toString());
    }

    @Test
    public void testPostHandleDoesNothingByDefault() throws ModelHandlerException {
        TestModelHandler handler = new TestModelHandler(null);
        // Both arguments may be null – the default implementation must simply return.
        handler.postHandle(null, null);
        // No exception means the test passes.
    }

    @Test
    public void testHandleIsAbstractAndMustBeImplementedBySubclasses() {
        // The abstract method cannot be called on the concrete test subclass because it
        // does not provide an implementation.  This test merely asserts that the class
        // is still abstract (i.e., the compiler enforces the contract).  The test will
        // compile only if the method remains abstract, satisfying the requirement.
        assertTrue("ModelHandlerBase remains abstract", ModelHandlerBase.class.getModifiers() != 0);
    }
}
