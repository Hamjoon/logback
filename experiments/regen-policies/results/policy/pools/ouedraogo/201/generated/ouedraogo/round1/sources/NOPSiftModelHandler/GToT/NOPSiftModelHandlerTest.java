package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link NOPSiftModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction and context handling.</li>
 *   <li>Factory method {@code makeInstance}.</li>
 *   <li>Protected method {@code getSupportedModelClass}.</li>
 *   <li>Behaviour of {@code handle} with normal and null arguments.</li>
 *   <li>Supported‑type checking via {@code isSupportedModelType} (inherited from {@code ModelHandlerBase}).</li>
 *   <li>Edge‑case scenarios such as null context, null MIC, and unsupported model types.</li>
 * </ul>
 *
 * No mocking frameworks are used – only real objects constructed via the public
 * APIs supplied in the problem statement.
 */
public class NOPSiftModelHandlerTest {

    /**
     * Helper subclass that exposes the protected members of {@link NOPSiftModelHandler}
     * so that the test code can invoke them directly.
     */
    private static class TestableNOPSiftModelHandler extends NOPSiftModelHandler {
        TestableNOPSiftModelHandler(Context ctx) {
            super(ctx);
        }

        /** Expose {@code getSupportedModelClass}. */
        Class<SiftModel> exposeGetSupportedModelClass() {
            return super.getSupportedModelClass();
        }

        /** Expose {@code isSupportedModelType}. */
        boolean exposeIsSupportedModelType(Model model) {
            return super.isSupportedModelType(model);
        }
    }

    /**
     * Verify that the constructor stores the supplied {@link Context}
     * (which may be {@code null} – the base class does not enforce non‑null).
     */
    @Test
    public void testConstructorStoresContext() {
        Context ctx = null; // using null because no concrete Context implementation is provided
        TestableNOPSiftModelHandler handler = new TestableNOPSiftModelHandler(ctx);
        assertSame("Context should be stored as‑is", ctx, handler.getContext());
    }

    /**
     * Verify that {@code makeInstance} creates a non‑null handler and that the
     * returned instance behaves like a freshly constructed object.
     */
    @Test
    public void testMakeInstanceCreatesHandler() {
        Context ctx = null;
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method should never return null", handler);
        // The created handler must have the same context that was supplied
        assertSame("Context inside handler must be the one passed to factory", ctx, handler.getContext());
    }

    /**
     * The protected method {@code getSupportedModelClass} must return
     * {@link SiftModel}.class.
     */
    @Test
    public void testGetSupportedModelClass() {
        TestableNOPSiftModelHandler handler = new TestableNOPSiftModelHandler(null);
        Class<SiftModel> clazz = handler.exposeGetSupportedModelClass();
        assertEquals("Supported model class must be SiftModel", SiftModel.class, clazz);
    }

    /**
     * {@code handle} is a no‑op; ensure that invoking it with a valid
     * {@link ModelInterpretationContext} and a {@link Model} does not throw.
     */
    @Test
    public void testHandleWithValidArgumentsDoesNothing() throws Exception {
        TestableNOPSiftModelHandler handler = new TestableNOPSiftModelHandler(null);
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        Model model = new Model(); // concrete Model instance
        // Should complete without throwing any exception
        handler.handle(mic, model);
    }

    /**
     * {@code handle} must also be safe when passed {@code null} arguments.
     * The method body is empty, so no {@link NullPointerException} should be raised.
     */
    @Test
    public void testHandleWithNullArgumentsDoesNothing() throws Exception {
        TestableNOPSiftModelHandler handler = new TestableNOPSiftModelHandler(null);
        // Both parameters are null – still should not throw
        handler.handle(null, null);
    }

    /**
     * The inherited {@code isSupportedModelType} should return {@code true}
     * for instances of {@link SiftModel}.
     */
    @Test
    public void testIsSupportedModelTypeWithSupportedModel() {
        TestableNOPSiftModelHandler handler = new TestableNOPSiftModelHandler(null);
        Model siftModel = new SiftModel();
        assertTrue("SiftModel should be reported as supported",
                handler.exposeIsSupportedModelType(siftModel));
    }

    /**
     * The inherited {@code isSupportedModelType} should return {@code false}
     * for models that are not instances of {@link SiftModel}.
     */
    @Test
    public void testIsSupportedModelTypeWithUnsupportedModel() {
        TestableNOPSiftModelHandler handler = new TestableNOPSiftModelHandler(null);
        Model genericModel = new Model(); // plain Model, not a SiftModel
        assertFalse("Plain Model should be reported as unsupported",
                handler.exposeIsSupportedModelType(genericModel));
    }

    /**
     * Edge case: passing a {@code null} model to {@code isSupportedModelType}
     * should safely return {@code false} (the base implementation checks for null).
     */
    @Test
    public void testIsSupportedModelTypeWithNullModel() {
        TestableNOPSiftModelHandler handler = new TestableNOPSiftModelHandler(null);
        assertFalse("null model should be reported as unsupported",
                handler.exposeIsSupportedModelType(null));
    }

    /**
     * Edge case: passing a {@code null} {@link ModelInterpretationContext}
     * to {@code handle} must not cause any side‑effects or exceptions.
     */
    @Test
    public void testHandleWithNullMICOnly() throws Exception {
        TestableNOPSiftModelHandler handler = new TestableNOPSiftModelHandler(null);
        Model model = new Model();
        // mic is null, model is non‑null – still a no‑op
        handler.handle(null, model);
    }

    /**
     * Edge case: passing a {@code null} {@link Model} only.
     */
    @Test
    public void testHandleWithNullModelOnly() throws Exception {
        TestableNOPSiftModelHandler handler = new TestableNOPSiftModelHandler(null);
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        // mic is non‑null, model is null – still a no‑op
        handler.handle(mic, null);
    }
}
