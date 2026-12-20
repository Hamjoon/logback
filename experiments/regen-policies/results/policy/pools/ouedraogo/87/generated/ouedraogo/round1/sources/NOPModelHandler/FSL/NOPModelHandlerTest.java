package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class NOPModelHandlerTest {

    /**
     * Verify that {@link NOPModelHandler#makeInstance(Context, ModelInterpretationContext)}
     * creates a non‑null handler even when a {@code null} {@link Context}
     * and a {@code null} {@link ModelInterpretationContext} are supplied.
     */
    @Test
    public void testMakeInstanceWithNullArguments() {
        NOPModelHandler handler = NOPModelHandler.makeInstance(null, null);
        assertNotNull("Factory method must not return null", handler);
        // The handler inherits {@code getContext()} from ContextAwareBase.
        assertNull("Context should be null when constructed with null", handler.getContext());
    }

    /**
     * The {@code handle} method is a no‑op.  This test ensures that invoking it
     * does not throw an exception and does not modify the supplied {@link Model}.
     */
    @Test
    public void testHandleDoesNothing() {
        NOPModelHandler handler = new NOPModelHandler(null);
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        Model model = new Model();

        // Preserve a snapshot of the model's observable state before the call.
        boolean skippedBefore = model.isSkipped();
        boolean handledBefore = model.isHandled();
        String tagBefore = model.getTag();
        int lineBefore = model.getLineNumber();

        // The method should complete silently.
        handler.handle(mic, model);

        // Verify that observable state is unchanged.
        assertEquals("Skipped flag must remain unchanged", skippedBefore, model.isSkipped());
        assertEquals("Handled flag must remain unchanged", handledBefore, model.isHandled());
        assertEquals("Tag must remain unchanged", tagBefore, model.getTag());
        assertEquals("Line number must remain unchanged", lineBefore, model.getLineNumber());
    }

    /**
     * {@code toString()} is inherited from {@link ModelHandlerBase}.  The contract
     * for that class (in the real Logback source) returns a string that contains the
     * simple class name.  This test checks that the result is non‑null and contains
     * the expected class name.
     */
    @Test
    public void testToStringContainsClassName() {
        NOPModelHandler handler = new NOPModelHandler(null);
        String str = handler.toString();
        assertNotNull("toString() must not return null", str);
        assertTrue("toString() should contain the class name",
                str.contains(NOPModelHandler.class.getSimpleName()));
    }

    /**
     * The protected method {@code getSupportedModelClass()} should return the
     * {@link Model} class (the default implementation in {@code ModelHandlerBase}
     * works that way).  Because the method is protected we use reflection to
     * invoke it.
     */
    @Test
    public void testGetSupportedModelClassViaReflection() throws Exception {
        NOPModelHandler handler = new NOPModelHandler(null);
        Method method = ModelHandlerBase.class.getDeclaredMethod("getSupportedModelClass");
        method.setAccessible(true);
        Class<?> supported = (Class<?>) method.invoke(handler);
        assertNotNull("Supported model class must not be null", supported);
        assertEquals("Supported model class should be Model", Model.class, supported);
    }

    /**
     * The protected method {@code isSupportedModelType(Model)} returns {@code true}
     * when the model instance is of the class returned by {@code getSupportedModelClass()}.
     * We again use reflection to call the method.
     */
    @Test
    public void testIsSupportedModelTypeViaReflection() throws Exception {
        NOPModelHandler handler = new NOPModelHandler(null);
        Model model = new Model();

        Method isSupportedMethod = ModelHandlerBase.class.getDeclaredMethod("isSupportedModelType", Model.class);
        isSupportedMethod.setAccessible(true);
        Boolean result = (Boolean) isSupportedMethod.invoke(handler, model);
        assertTrue("Model instance should be reported as supported", result);
    }

    /**
     * Ensure that calling {@code handle} with a {@code null} model does not
     * throw a {@link NullPointerException}.  The contract of the base class
     * does not forbid a null model, and the NOP implementation simply returns.
     */
    @Test
    public void testHandleWithNullModel() {
        NOPModelHandler handler = new NOPModelHandler(null);
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        // No exception should be thrown.
        handler.handle(mic, null);
    }

    /**
     * Verify that {@code postHandle} (inherited from {@code ModelHandlerBase})
     * does not throw when invoked on a NOP handler.  The default implementation
     * is a no‑op, so the call should succeed.
     */
    @Test
    public void testPostHandleDoesNotThrow() throws Exception {
        NOPModelHandler handler = new NOPModelHandler(null);
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        Model model = new Model();

        // Use reflection because {@code postHandle} is declared in the base class.
        Method postHandle = ModelHandlerBase.class.getMethod("postHandle",
                ModelInterpretationContext.class, Model.class);
        // The method declares {@code throws ModelHandlerException}, but the
        // NOP implementation never throws it.
        postHandle.invoke(handler, mic, model);
        // If we reach here, no exception was thrown.
    }
}
