package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class NOPModelHandlerTest {

    /**
     * Verify that the constructor accepts a {@code null} Context without throwing
     * and that the created instance is of the expected type.
     */
    @Test
    public void constructorAcceptsNullContext() {
        NOPModelHandler handler = new NOPModelHandler(null);
        assertNotNull("Handler instance should not be null", handler);
        assertTrue("Handler should be instance of NOPModelHandler", handler instanceof NOPModelHandler);
    }

    /**
     * Verify that {@code makeInstance} returns a fresh, non‑null {@code NOPModelHandler}
     * even when both arguments are {@code null}. The method is a simple factory and
     * must not retain state from previous invocations.
     */
    @Test
    public void makeInstanceCreatesNewHandlerEvenWithNulls() {
        NOPModelHandler h1 = NOPModelHandler.makeInstance(null, null);
        NOPModelHandler h2 = NOPModelHandler.makeInstance(null, null);

        assertNotNull("Factory must not return null", h1);
        assertNotNull("Factory must not return null on second call", h2);
        assertNotSame("Two calls to makeInstance should produce distinct objects", h1, h2);
    }

    /**
     * The {@code handle} method is a no‑op. This test simply ensures that it does not
     * throw any exception for normal and edge‑case inputs (null model, null context,
     * and a regular {@code Model} instance).
     */
    @Test
    public void handleIsNoOpAndAcceptsNulls() {
        NOPModelHandler handler = new NOPModelHandler(null);
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        Model model = new Model();

        // 1) both arguments non‑null
        handler.handle(mic, model);

        // 2) null model
        handler.handle(mic, null);

        // 3) null interpretation context (should still be safe – the method does nothing)
        handler.handle(null, model);
    }

    /**
     * {@code postHandle} is inherited from {@code ModelHandlerBase}. The default
     * implementation is also a no‑op, so we verify that invoking it does not
     * result in an exception for typical arguments.
     */
    @Test
    public void postHandleIsNoOp() throws Exception {
        NOPModelHandler handler = new NOPModelHandler(null);
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        Model model = new Model();

        // The method is declared to throw ModelHandlerException; we simply call it.
        handler.postHandle(mic, model);
    }

    /**
     * The {@code toString} implementation is inherited. At minimum it must return a
     * non‑null string that contains the simple class name. This test checks those
     * expectations without depending on the exact format.
     */
    @Test
    public void toStringReturnsNonNullContainingClassName() {
        NOPModelHandler handler = new NOPModelHandler(null);
        String s = handler.toString();
        assertNotNull("toString must not return null", s);
        assertTrue("toString should contain class name", s.contains(NOPModelHandler.class.getSimpleName()));
    }

    /**
     * {@code getSupportedModelClass} and {@code isSupportedModelType} are protected.
     * We access them via reflection to ensure they behave consistently:
     * <ul>
     *   <li>{@code getSupportedModelClass} should return a {@code Class} object.</li>
     *   <li>{@code isSupportedModelType} should return {@code true} when the supplied
     *       model is an instance of the supported class, otherwise {@code false}.</li>
     * </ul>
     * The exact class returned by {@code getSupportedModelClass} is implementation‑dependent,
     * but for a NOP handler we expect it to be {@code Model.class} (the most generic type).
     */
    @Test
    public void protectedSupportedModelMethodsWorkAsExpected() throws Exception {
        NOPModelHandler handler = new NOPModelHandler(null);

        // Access protected getSupportedModelClass()
        Method getSupportedModelClass = ModelHandlerBase.class.getDeclaredMethod("getSupportedModelClass");
        getSupportedModelClass.setAccessible(true);
        Class<?> supportedClass = (Class<?>) getSupportedModelClass.invoke(handler);
        assertNotNull("Supported model class must not be null", supportedClass);
        // For a NOP handler the most reasonable expectation is Model.class
        assertEquals("Supported model class should be Model.class", Model.class, supportedClass);

        // Access protected isSupportedModelType(Model)
        Method isSupportedModelType = ModelHandlerBase.class.getDeclaredMethod("isSupportedModelType", Model.class);
        isSupportedModelType.setAccessible(true);
        Model model = new Model();

        boolean result = (boolean) isSupportedModelType.invoke(handler, model);
        // Because the supported class is Model.class, any Model instance should be supported.
        assertTrue("Model instance should be reported as supported", result);

        // A subclass of Model that is not assignable to the supported class (if any) would return false.
        // We simulate this by passing null – the implementation should safely handle it.
        boolean nullResult = (boolean) isSupportedModelType.invoke(handler, (Object) null);
        assertFalse("null model should not be considered supported", nullResult);
    }
}
