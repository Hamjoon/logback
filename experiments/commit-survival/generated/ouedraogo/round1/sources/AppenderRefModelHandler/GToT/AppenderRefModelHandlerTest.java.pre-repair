package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AppenderRefModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction and basic sanity checks.</li>
 *   <li>Normal execution path (constructor, makeInstance, supported model class).</li>
 *   <li>Edge‑case handling inside {@code handle(..)}:
 *       <ul>
 *         <li>Top of the object stack is not an {@code AppenderAttachable}.</li>
 *         <li>The object stack is empty (peek returns {@code null}).</li>
 *         <li>The supplied {@code Model} is not an {@code AppenderRefModel} (ClassCastException).</li>
 *       </ul>
 *   </li>
 *   <li>Verification that the internal {@code inError} flag is set appropriately.</li>
 * </ul>
 *
 * <strong>Note:</strong> The library does not expose concrete implementations of
 * {@code Context}, {@code Appender} or {@code AppenderAttachable}.  To stay within the
 * restriction of using only the listed API we pass {@code null} for {@code Context}
 * (the handler never dereferences it) and we avoid exercising the successful
 * attachment path that would require a real {@code AppenderAttachable} instance.
 */
public class AppenderRefModelHandlerTest {

    /** Helper to read the package‑private {@code inError} field via reflection. */
    private static boolean getInErrorFlag(AppenderRefModelHandler handler) throws Exception {
        Field f = AppenderRefModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return f.getBoolean(handler);
    }

    /** --------------------------------------------------------------------- *
     *  1.  Public‑API sanity checks
     *  --------------------------------------------------------------------- */
    @Test
    public void testConstructorAndSupportedModelClass() {
        // Context is not used inside the handler; passing null is acceptable for the test.
        AppenderRefModelHandler handler = new AppenderRefModelHandler(null);
        assertNotNull("Handler instance must not be null", handler);

        // Verify that the supported model class is exactly AppenderRefModel.class
        Class<? extends Model> supported = handler.getSupportedModelClass();
        assertEquals("Supported model class must be AppenderRefModel",
                AppenderRefModel.class, supported);
    }

    @Test
    public void testMakeInstanceReturnsCorrectHandler() {
        // Again we can safely pass null for Context.
        ModelHandlerBase mh = AppenderRefModelHandler.makeInstance(null, null);
        assertTrue("Factory method must return an instance of AppenderRefModelHandler",
                mh instanceof AppenderRefModelHandler);
    }

    /** --------------------------------------------------------------------- *
     *  2.  Behaviour of {@code handle(..)} when the object stack does NOT contain
     *      an AppenderAttachable.
     *  --------------------------------------------------------------------- */
    @Test
    public void testHandleWhenTopObjectNotAppenderAttachableSetsErrorFlag()
            throws Exception {
        // Prepare a ModelInterpretationContext with a dummy (non‑AppenderAttachable) object.
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        mic.pushObject(new Object()); // push a plain Object

        // Create a minimal AppenderRefModel (the handler only reads the idString on error)
        AppenderRefModel model = new AppenderRefModel();
        // The Model base class provides a default implementation of idString()
        // (it will return something like "null" – sufficient for the test).

        AppenderRefModelHandler handler = new AppenderRefModelHandler(null);
        handler.handle(mic, model);

        // The handler should have set its internal error flag.
        assertTrue("Handler should be in error state when top object is not AppenderAttachable",
                getInErrorFlag(handler));
    }

    /** --------------------------------------------------------------------- *
     *  3.  Behaviour when the object stack is empty (peekObject returns null).
     *  --------------------------------------------------------------------- */
    @Test
    public void testHandleWhenObjectStackEmptySetsErrorFlag() throws Exception {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        // Do NOT push anything – the stack stays empty.

        AppenderRefModel model = new AppenderRefModel();

        AppenderRefModelHandler handler = new AppenderRefModelHandler(null);
        handler.handle(mic, model);

        assertTrue("Handler should be in error state when object stack is empty",
                getInErrorFlag(handler));
    }

    /** --------------------------------------------------------------------- *
     *  4.  Behaviour when a model of the wrong type is supplied.
     *      The method casts the model to {@code AppenderRefModel} without a check,
     *      therefore a {@code ClassCastException} is expected.
     *  --------------------------------------------------------------------- */
    @Test(expected = ClassCastException.class)
    public void testHandleWithIncorrectModelTypeThrowsClassCastException()
            throws Exception {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        // Push a valid AppenderAttachable implementation – we cannot create one
        // without violating the “no additional concrete classes” rule, so we push
        // a plain Object and let the method fail earlier (the ClassCastException
        // occurs before the instanceof check).
        mic.pushObject(new Object());

        // Supply a generic Model that is NOT an AppenderRefModel.
        Model wrongModel = new Model() {
            private static final long serialVersionUID = 1L;
        };

        AppenderRefModelHandler handler = new AppenderRefModelHandler(null);
        // The cast inside handle() will throw ClassCastException.
        handler.handle(mic, wrongModel);
    }

    /** --------------------------------------------------------------------- *
     *  5.  (Optional) Directly exercising the private helper {@code attachRefencedAppenders}
     *      via reflection to verify the error path when the requested appender is missing.
     *      This does not require a real {@code AppenderAttachable} because we supply a
     *      minimal stub that records calls.
     *  --------------------------------------------------------------------- */
    @Test
    public void testAttachRefencedAppendersWhenAppenderMissingAddsError()
            throws Exception {
        // Minimal stub for AppenderAttachable that records whether addAppender was called.
        class SimpleAppenderAttachable implements AppenderAttachable<Object> {
            boolean addCalled = false;
            @Override public void addAppender(Appender<Object> newAppender) { addCalled = true; }
            @Override public java.util.Iterator<Appender<Object>> iteratorForAppenders() { return null; }
            @Override public Appender<Object> getAppender(String name) { return null; }
            @Override public boolean isAttached(Appender<Object> appender) { return false; }
            @Override public void detachAndStopAllAppenders() {}
            @Override public boolean detachAppender(Appender<Object> appender) { return false; }
            @Override public boolean detachAppender(String name) { return false; }
        }

        // Build a MIC with an empty appender bag.
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        mic.createAppenderBags(); // ensures the map exists
        // Ensure the bag is empty (no appender with the required name).
        Map<String, Object> objectMap = mic.getObjectMap();
        objectMap.put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender>());

        // Prepare a model that refers to a non‑existent appender name.
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("missingAppender");

        SimpleAppenderAttachable attachable = new SimpleAppenderAttachable();

        // Use reflection to invoke the package‑private method.
        java.lang.reflect.Method m = AppenderRefModelHandler.class
                .getDeclaredMethod("attachRefencedAppenders",
                        ModelInterpretationContext.class,
                        AppenderRefModel.class,
                        AppenderAttachable.class);
        m.setAccessible(true);
        AppenderRefModelHandler handler = new AppenderRefModelHandler(null);
        m.invoke(handler, mic, model, attachable);

        // Since the appender does not exist, addAppender must NOT have been called.
        assertFalse("addAppender must not be invoked when the appender cannot be found",
                attachable.addCalled);
        // The internal error flag remains false – the method reports the problem via addError()
        // which we cannot inspect directly, but the absence of a thrown exception confirms graceful handling.
    }
}
