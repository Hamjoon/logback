package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link NOPSiftModelHandler}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Construction with a {@code null} {@link Context} (the handler does not use the context).</li>
 *   <li>Factory method {@code makeInstance(..)} – correct type and non‑null result.</li>
 *   <li>Returned supported model class – must be {@link SiftModel}.</li>
 *   <li>The {@code handle(..)} method – it must be a no‑op, accept any arguments
 *       (including {@code null}) and leave the model unchanged.</li>
 *   <li>Protected {@code isSupportedModelType(..)} logic via reflection – should
 *       recognise {@link SiftModel} and reject unrelated {@link Model} instances.</li>
 * </ul>
 *
 * <p>Only the public APIs listed in the prompt are used; no mocking framework or
 * additional library classes are introduced.
 */
public class NOPSiftModelHandlerTest {

    private NOPSiftModelHandler handler;
    private ModelInterpretationContext mic;

    /**
     * Set up a handler and a minimal {@link ModelInterpretationContext}
     * using {@code null} as the {@link Context}. The concrete implementation
     * of {@code ModelInterpretationContext} does not require a real context
     * for the behaviour exercised in these tests.
     */
    @Before
    public void setUp() {
        // Passing null is safe because NOPSiftModelHandler does not dereference the context.
        handler = new NOPSiftModelHandler(null);
        mic = new ModelInterpretationContext(null);
    }

    /**
     * Verify that the constructor does not throw and that the created
     * instance is of the expected type.
     */
    @Test
    public void constructorCreatesInstance() {
        assertNotNull("Handler instance must not be null", handler);
        assertTrue("Handler must be instance of NOPSiftModelHandler",
                handler instanceof NOPSiftModelHandler);
    }

    /**
     * The static factory method must return a fresh, non‑null handler
     * that is of the correct class.
     */
    @Test
    public void makeInstanceCreatesFreshHandler() {
        NOPSiftModelHandler fresh = NOPSiftModelHandler.makeInstance(null, null);
        assertNotNull("Factory method must not return null", fresh);
        assertNotSame("Factory should create a new instance", handler, fresh);
        assertEquals("Supported model class must be SiftModel",
                SiftModel.class, fresh.getSupportedModelClass());
    }

    /**
     * Direct check of {@code getSupportedModelClass()} – the handler is
     * intended to support only {@link SiftModel}.
     */
    @Test
    public void getSupportedModelClassReturnsSiftModel() {
        Class<SiftModel> cls = handler.getSupportedModelClass();
        assertEquals("Supported model class should be SiftModel", SiftModel.class, cls);
    }

    /**
     * The {@code handle(..)} method is deliberately a no‑op. This test
     * confirms that invoking it does not alter the supplied {@link Model}
     * and does not throw any exception, even when {@code null} arguments are
     * supplied.
     */
    @Test
    public void handleIsNoOpForRegularModel() throws ModelHandlerException {
        Model genericModel = new Model();
        // Ensure the model starts in a known state
        assertFalse("Model should not be skipped initially", genericModel.isSkipped());

        // Call handle – should not change the model
        handler.handle(mic, genericModel);
        assertFalse("Model must remain not skipped after handle()", genericModel.isSkipped());
        assertFalse("Model must remain not handled after handle()", genericModel.isHandled());
    }

    /**
     * Same no‑op verification with a {@link SiftModel} instance.
     */
    @Test
    public void handleIsNoOpForSiftModel() throws ModelHandlerException {
        SiftModel siftModel = new SiftModel();
        // Mark the model as handled to see that handle does NOT reset it.
        siftModel.markAsHandled();
        assertTrue("Pre‑condition: model must be marked handled", siftModel.isHandled());

        handler.handle(mic, siftModel);

        assertTrue("Model must stay handled after handle()", siftModel.isHandled());
    }

    /**
     * Verify that {@code handle(..)} tolerates {@code null} arguments.
     * Since the implementation is empty, no exception should be thrown.
     */
    @Test
    public void handleAcceptsNullArguments() throws ModelHandlerException {
        // No exception expected
        handler.handle(null, null);
    }

    /**
     * The protected {@code isSupportedModelType(..)} method is exercised
     * via reflection. It should return {@code true} for a {@link SiftModel}
     * and {@code false} for any other {@link Model} subclass.
     */
    @Test
    public void isSupportedModelTypeDetectsCorrectly() throws Exception {
        Method isSupported = ModelHandlerBase.class
                .getDeclaredMethod("isSupportedModelType", Model.class);
        isSupported.setAccessible(true);

        // Positive case – SiftModel
        SiftModel siftModel = new SiftModel();
        Boolean resultSift = (Boolean) isSupported.invoke(handler, siftModel);
        assertTrue("SiftModel must be recognised as supported", resultSift);

        // Negative case – plain Model
        Model plainModel = new Model();
        Boolean resultPlain = (Boolean) isSupported.invoke(handler, plainModel);
        assertFalse("Plain Model must NOT be recognised as supported", resultPlain);
    }

    /**
     * Edge case: passing {@code null} to the protected
     * {@code isSupportedModelType(..)} should safely return {@code false}
     * rather than throwing an unexpected exception.
     */
    @Test
    public void isSupportedModelTypeHandlesNullGracefully() throws Exception {
        Method isSupported = ModelHandlerBase.class
                .getDeclaredMethod("isSupportedModelType", Model.class);
        isSupported.setAccessible(true);

        Boolean result = (Boolean) isSupported.invoke(handler, new Object[]{null});
        assertFalse("Null model should not be considered supported", result);
    }
}
