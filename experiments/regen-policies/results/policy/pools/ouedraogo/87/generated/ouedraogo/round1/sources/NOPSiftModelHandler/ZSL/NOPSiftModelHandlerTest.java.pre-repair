package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class NOPSiftModelHandlerTest {

    /**
     * Helper method that creates a handler with a {@code null} context.
     * The production code never dereferences the context, therefore a
     * {@code null} value is sufficient for unit‑testing purposes.
     */
    private NOPSiftModelHandler createHandler() {
        return new NOPSiftModelHandler(null);
    }

    /**
     * Verify that the static factory method returns a non‑null instance
     * and that the returned object is of the expected concrete type.
     */
    @Test
    public void testMakeInstance() {
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(null, null);
        assertNotNull("Factory should never return null", handler);
        assertTrue("Factory must return a NOPSiftModelHandler", handler instanceof NOPSiftModelHandler);
    }

    /**
     * The constructor should store the supplied context (even if it is {@code null}).
     * We simply verify that the object can be created without throwing.
     */
    @Test
    public void testConstructorAcceptsNullContext() {
        // No exception expected
        new NOPSiftModelHandler(null);
    }

    /**
     * The handler declares that it supports {@link SiftModel}.
     */
    @Test
    public void testGetSupportedModelClass() {
        NOPSiftModelHandler handler = createHandler();
        Class<SiftModel> clazz = handler.getSupportedModelClass();
        assertEquals("Supported class must be SiftModel", SiftModel.class, clazz);
    }

    /**
     * The {@code handle} method is a no‑op. The test ensures that invoking it
     * with a valid {@link ModelInterpretationContext} and a {@link SiftModel}
     * does not throw any exception.
     */
    @Test
    public void testHandleDoesNothing() throws Exception {
        NOPSiftModelHandler handler = createHandler();
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        Model model = new SiftModel();

        // Should complete silently
        handler.handle(mic, model);
    }

    /**
     * The protected {@code isSupportedModelType} method should return {@code true}
     * for instances of the supported class and {@code false} for any other model.
     * We access the method via reflection because it is not part of the public API.
     */
    @Test
    public void testIsSupportedModelTypeReflection() throws Exception {
        NOPSiftModelHandler handler = createHandler();

        // Obtain the protected method from the superclass
        Method isSupportedMethod = ModelHandlerBase.class.getDeclaredMethod("isSupportedModelType", Model.class);
        isSupportedMethod.setAccessible(true);

        // Positive case – SiftModel
        Model siftModel = new SiftModel();
        boolean supported = (Boolean) isSupportedMethod.invoke(handler, siftModel);
        assertTrue("SiftModel should be reported as supported", supported);

        // Negative case – plain Model
        Model genericModel = new Model();
        supported = (Boolean) isSupportedMethod.invoke(handler, genericModel);
        assertFalse("Plain Model should NOT be reported as supported", supported);
    }

    /**
     * The default implementation of {@code postHandle} in {@link ModelHandlerBase}
     * is expected to be a no‑op. The test simply calls it and verifies that no
     * exception propagates.
     */
    @Test
    public void testPostHandleDoesNothing() throws Exception {
        NOPSiftModelHandler handler = createHandler();
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        Model model = new SiftModel();

        // Should complete without throwing
        handler.postHandle(mic, model);
    }

    /**
     * The {@code toString} method inherited from {@link ModelHandlerBase}
     * must return a non‑null string representation.
     */
    @Test
    public void testToStringIsNonNull() {
        NOPSiftModelHandler handler = createHandler();
        String repr = handler.toString();
        assertNotNull("toString must not return null", repr);
        assertFalse("toString should not be empty", repr.trim().isEmpty());
    }

    /**
     * Verify that calling {@code handle} with a {@code null} model results
     * in a {@link NullPointerException}. This behaviour is defined by the
     * contract of the base class (it dereferences the argument), and the test
     * documents the expected failure mode.
     */
    @Test(expected = NullPointerException.class)
    public void testHandleWithNullModelThrowsNPE() throws Exception {
        NOPSiftModelHandler handler = createHandler();
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        handler.handle(mic, null);
    }

    /**
     * Verify that calling {@code handle} with a {@code null} interpretation
     * context also results in a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testHandleWithNullMicThrowsNPE() throws Exception {
        NOPSiftModelHandler handler = createHandler();
        Model model = new SiftModel();
        handler.handle(null, model);
    }
}
