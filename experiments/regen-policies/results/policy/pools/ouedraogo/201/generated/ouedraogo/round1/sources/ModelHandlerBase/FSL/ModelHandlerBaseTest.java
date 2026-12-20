package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link ModelHandlerBase}.
 *
 * The tests use a concrete subclass defined inside this test class to expose the
 * protected members of {@code ModelHandlerBase} and to provide a concrete
 * implementation of the abstract {@code handle} method.
 *
 * No external mocking frameworks are used; only real objects from the public
 * API are instantiated.
 */
public class ModelHandlerBaseTest {

    /**
     * Simple concrete subclass of {@link ModelHandlerBase} that uses the default
     * {@code getSupportedModelClass()} implementation.
     */
    private static class DefaultHandler extends ModelHandlerBase {
        public DefaultHandler(Context context) {
            super(context);
        }

        // expose the protected method for testing
        public Class<? extends Model> exposeSupportedClass() {
            return getSupportedModelClass();
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            // no‑op for testing
        }
    }

    /**
     * Concrete subclass that overrides {@code getSupportedModelClass()} to return
     * {@link SubModel}. This allows us to test the negative branch of
     * {@code isSupportedModelType(...)}.
     */
    private static class OverriddenHandler extends ModelHandlerBase {
        public OverriddenHandler(Context context) {
            super(context);
        }

        @Override
        protected Class<? extends Model> getSupportedModelClass() {
            return SubModel.class;
        }

        // expose the protected method for testing
        public boolean checkSupported(Model model) {
            return isSupportedModelType(model);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException {
            // no‑op for testing
        }
    }

    /**
     * Simple subclass of {@link Model} used to represent a model type that is
     * *not* supported by {@link DefaultHandler}.
     */
    private static class SubModel extends Model {
        // no additional behavior required for the test
    }

    /**
     * Verify that the constructor correctly stores the supplied {@link Context}.
     * The test passes {@code null} because a concrete {@code Context}
     * implementation is not required for the behavior under test.
     */
    @Test
    public void constructorShouldStoreContext() {
        Context nullContext = null;
        DefaultHandler handler = new DefaultHandler(nullContext);
        assertNull("Context should be null when passed null to the constructor", handler.getContext());
    }

    /**
     * The default implementation of {@code getSupportedModelClass()} should return
     * {@link Model}. This test validates that contract.
     */
    @Test
    public void defaultSupportedModelClassIsModel() {
        DefaultHandler handler = new DefaultHandler(null);
        assertEquals("Default supported model class must be Model.class",
                Model.class, handler.exposeSupportedClass());
    }

    /**
     * When the model instance is of the supported type, {@code isSupportedModelType}
     * must return {@code true}.
     */
    @Test
    public void isSupportedModelTypeReturnsTrueForSupportedModel() {
        DefaultHandler handler = new DefaultHandler(null);
        Model model = new Model(); // plain Model instance
        assertTrue("Model of type Model should be supported by the default handler",
                handler.isSupportedModelType(model));
    }

    /**
     * When the model instance is *not* of the type declared by
     * {@code getSupportedModelClass()}, the method must return {@code false}.
     */
    @Test
    public void isSupportedModelTypeReturnsFalseForUnsupportedModel() {
        OverriddenHandler handler = new OverriddenHandler(null);
        Model baseModel = new Model(); // not an instance of SubModel
        assertFalse("Base Model should NOT be supported when handler expects SubModel",
                handler.checkSupported(baseModel));
    }

    /**
     * The {@code toString()} implementation should return the fully qualified
     * class name of the concrete handler.
     */
    @Test
    public void toStringShouldReturnClassName() {
        DefaultHandler handler = new DefaultHandler(null);
        assertEquals("toString() must return the concrete class name",
                DefaultHandler.class.getName(),
                handler.toString());
    }

    /**
     * The default {@code postHandle(...)} implementation does nothing and must not
     * throw any exception, regardless of the arguments supplied.
     */
    @Test
    public void postHandleDoesNotThrow() throws Exception {
        DefaultHandler handler = new DefaultHandler(null);
        // Both arguments may be null because the default implementation does not use them.
        handler.postHandle(null, null);
        // If we reach this line, no exception was thrown – test passes.
    }
}
