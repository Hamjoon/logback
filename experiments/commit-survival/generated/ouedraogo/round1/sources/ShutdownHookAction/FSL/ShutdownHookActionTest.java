package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ShutdownHookActionTest {

    /**
     * Helper that makes the protected {@code validPreconditions} method
     * accessible via reflection.
     */
    private static boolean invokeValidPreconditions(ShutdownHookAction action,
                                                     SaxEventInterpretationContext ctx,
                                                     String name,
                                                     Attributes attrs) throws Exception {
        java.lang.reflect.Method m = BaseModelAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ctx, name, attrs);
    }

    /**
     * Helper that makes the protected {@code buildCurrentModel} method
     * accessible via reflection.
     */
    private static Model invokeBuildCurrentModel(ShutdownHookAction action,
                                                 SaxEventInterpretationContext ctx,
                                                 String name,
                                                 Attributes attrs) throws Exception {
        java.lang.reflect.Method m = BaseModelAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ctx, name, attrs);
    }

    @Test
    public void validPreconditionsShouldAlwaysReturnTrue() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();

        // Use a minimal SaxEventInterpretationContext (real object with mocks)
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        Attributes emptyAttrs = new AttributesImpl();

        assertTrue("validPreconditions must always be true (null context)",
                invokeValidPreconditions(action, null, "shutdownHook", emptyAttrs));

        assertTrue("validPreconditions must always be true (real context)",
                invokeValidPreconditions(action, ctx, "shutdownHook", emptyAttrs));
    }

    @Test
    public void buildCurrentModelShouldCreateShutdownHookModelWithClassName() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();

        // Prepare attributes containing the CLASS_ATTRIBUTE
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyHook");

        // Minimal context (required by the signature but not used inside the method)
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        Model model = invokeBuildCurrentModel(action, ctx, "shutdownHook", attrs);
        assertNotNull("Model must not be null", model);
        assertThat("Model must be an instance of ShutdownHookModel", model, instanceOf(ShutdownHookModel.class));

        // The ShutdownHookModel (via its superclass ComponentModel) stores the class name.
        // Use reflection to obtain the value because the getter is not part of the public API
        // provided in the exercise description.
        java.lang.reflect.Method getClassNameMethod = model.getClass().getMethod("getClassName");
        Object className = getClassNameMethod.invoke(model);
        assertEquals("com.example.MyHook", className);
    }

    @Test
    public void buildCurrentModelShouldHandleMissingClassAttribute() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();

        // Empty attributes – no CLASS_ATTRIBUTE present
        Attributes emptyAttrs = new AttributesImpl();

        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        Model model = invokeBuildCurrentModel(action, ctx, "shutdownHook", emptyAttrs);
        assertNotNull("Model must not be null", model);
        assertThat(model, instanceOf(ShutdownHookModel.class));

        // Expect the class name to be null when the attribute is absent
        java.lang.reflect.Method getClassNameMethod = model.getClass().getMethod("getClassName");
        Object className = getClassNameMethod.invoke(model);
        assertNull("Class name should be null when attribute is missing", className);
    }

    @Test
    public void beginShouldPushShutdownHookModelOntoContextStack() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();

        // Prepare attributes with a class name
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "org.sample.Hook");

        // Create a real SaxEventInterpretationContext with mocked collaborators
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Ensure the model stack is initially empty
        assertTrue("Model stack must be empty before begin()", ctx.isModelStackEmpty());

        // Invoke begin – this should create the model and push it onto the stack
        action.begin(ctx, "shutdownHook", attrs);

        // After begin, the stack must contain exactly one model
        assertFalse("Model stack must not be empty after begin()", ctx.isModelStackEmpty());

        Model top = ctx.peekModel();
        assertNotNull("Top model after begin must not be null", top);
        assertThat(top, instanceOf(ShutdownHookModel.class));

        // Verify that the class name stored in the model matches the attribute
        java.lang.reflect.Method getClassNameMethod = top.getClass().getMethod("getClassName");
        Object className = getClassNameMethod.invoke(top);
        assertEquals("org.sample.Hook", className);
    }

    @Test
    public void bodyShouldAcceptAnyTextWithoutAlteringContext() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();

        // Minimal context – the body method does not use the context for this action
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // The body method is declared in Action and does nothing by default,
        // but we still call it to ensure it does not throw.
        action.body(ctx, "any text that might appear inside <shutdownHook/>");
        // No exception means success – we assert true for clarity.
        assertTrue(true);
    }

    @Test
    public void endShouldNotThrowWhenModelStackIsEmpty() throws Exception {
        ShutdownHookAction action = new ShutdownHookAction();

        // Context with an empty model stack
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Directly call end – BaseModelAction's implementation may attempt to pop,
        // but it must handle an empty stack gracefully.
        action.end(ctx, "shutdownHook");
        // If no exception is thrown the test passes.
        assertTrue(true);
    }
}
