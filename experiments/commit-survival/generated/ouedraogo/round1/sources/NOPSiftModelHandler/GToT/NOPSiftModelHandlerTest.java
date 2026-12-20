package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link NOPSiftModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructors and static factory</li>
 *   <li>Returned supported model class</li>
 *   <li>Behaviour of {@code handle}</li>
 *   <li>Inherited helper {@code isSupportedModelType}</li>
 *   <li>Edge‑case arguments (nulls, wrong model type)</li>
 * </ul>
 *
 * The library does not expose a concrete {@link Context} implementation in the
 * supplied API list, therefore the tests deliberately use {@code null} for the
 * {@link Context} arguments – the {@code NOPSiftModelHandler} implementation
 * does not dereference the context, so this is safe and keeps the test
 * self‑contained.
 */
public class NOPSiftModelHandlerTest {

    /**
     * Verify that the public constructor creates a non‑null handler
     * even when a {@code null} context is supplied.
     */
    @Test
    public void testConstructorCreatesInstance() {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(null);
        assertNotNull("Handler should be instantiated", handler);
    }

    /**
     * Verify that the static factory method returns a new instance and that
     * passing {@code null} for both arguments does not cause an exception.
     */
    @Test
    public void testMakeInstanceCreatesHandler() {
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(null, null);
        assertNotNull("Factory method should create a handler", handler);
    }

    /**
     * The handler supports only {@link SiftModel}.  The method is protected,
     * but the test class resides in the same package, so it can be called
     * directly.
     */
    @Test
    public void testGetSupportedModelClassReturnsSiftModel() {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(null);
        Class<SiftModel> clazz = handler.getSupportedModelClass();
        assertEquals("Supported model class must be SiftModel", SiftModel.class, clazz);
    }

    /**
     * The {@code handle} method is a no‑op.  It must not throw any exception
     * when called with {@code null} arguments.
     */
    @Test
    public void testHandleDoesNotThrowWithNullArguments() throws ModelHandlerException {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(null);
        // Both arguments are null – the method should simply return.
        handler.handle(null, null);
    }

    /**
     * The {@code handle} method must also tolerate a valid {@link ModelInterpretationContext}
     * and a concrete {@link Model} (including a {@link SiftModel}) without throwing.
     */
    @Test
    public void testHandleDoesNotThrowWithValidArguments() throws ModelHandlerException {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(null);
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        Model model = new SiftModel(); // concrete, has default constructor
        handler.handle(mic, model);
    }

    /**
     * The inherited {@code isSupportedModelType} should return {@code true}
     * for instances of {@link SiftModel}.
     */
    @Test
    public void testIsSupportedModelTypeTrueForSiftModel() {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(null);
        Model sift = new SiftModel();
        assertTrue("SiftModel must be recognised as supported",
                handler.isSupportedModelType(sift));
    }

    /**
     * The inherited {@code isSupportedModelType} should return {@code false}
     * for a generic {@link Model} that is not a {@link SiftModel}.
     */
    @Test
    public void testIsSupportedModelTypeFalseForOtherModel() {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(null);
        Model generic = new Model(); // plain Model instance
        assertFalse("Plain Model must NOT be recognised as supported",
                handler.isSupportedModelType(generic));
    }

    /**
     * Edge case: passing a {@link Model} that has been marked as skipped.
     * The handler is a no‑op, therefore it must still not throw.
     */
    @Test
    public void testHandleWithSkippedModelDoesNotThrow() throws ModelHandlerException {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(null);
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        Model model = new SiftModel();
        model.markAsSkipped(); // set an internal flag
        handler.handle(mic, model);
    }

    /**
     * Edge case: calling {@code handle} with a {@code null} {@link ModelInterpretationContext}
     * but a non‑null model.  The implementation does nothing, so no exception should be raised.
     */
    @Test
    public void testHandleWithNullMicAndValidModelDoesNotThrow() throws ModelHandlerException {
        NOPSiftModelHandler handler = new NOPSiftModelHandler(null);
        Model model = new SiftModel();
        handler.handle(null, model);
    }
}
