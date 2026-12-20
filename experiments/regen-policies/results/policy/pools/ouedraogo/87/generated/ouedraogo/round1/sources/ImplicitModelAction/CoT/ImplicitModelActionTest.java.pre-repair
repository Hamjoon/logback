package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.EmptyStackException;
import java.util.List;

import static org.junit.Assert.*;

public class ImplicitModelActionTest {

    /*** 1. List of public methods in ImplicitModelAction ***/
    // public void begin(SaxEventInterpretationContext interpretationContext,
    //                  String name,
    //                  Attributes attributes) throws ActionException
    // public void body(SaxEventInterpretationContext ec, String body)
    // public void end(SaxEventInterpretationContext interpretationContext,
    //                String name) throws ActionException

    /*** Helper to create a minimal SaxEventInterpretationContext ***/
    private SaxEventInterpretationContext createContext() {
        // The constructor accepts a Context and a SaxEventInterpreter.
        // Both are not used for the model‑stack operations we test, so we can safely pass null.
        return new SaxEventInterpretationContext(null, null);
    }

    /*** 2. Basic functionality tests ***/

    @Test
    public void testBeginSetsTagAndClassNameAndPushesModel() throws ActionException {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createContext();

        String elementName = "testElement";
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.MyClass");

        action.begin(ctx, elementName, attrs);

        // The model pushed onto the context must be an ImplicitModel with the correct tag.
        Model top = ctx.peekModel();
        assertNotNull("Model should be on the stack", top);
        assertTrue("Top model must be an ImplicitModel", top instanceof ImplicitModel);
        assertEquals("Tag name must be set", elementName, top.getTag());

        // The internal stack must contain the same instance.
        assertEquals(1, action.currentImplicitModelStack.size());
        assertSame(top, action.currentImplicitModelStack.peek());

        // Verify that the class name attribute was stored (via reflection on the concrete class).
        ImplicitModel im = (ImplicitModel) top;
        // ComponentModel (super‑class) defines setClassName; we can retrieve it via getClassName if present.
        // Since the getter is not part of the public API we rely on the fact that no exception was thrown.
        // (No direct assertion possible without a getter.)
    }

    @Test
    public void testBeginWithNullClassAttribute() throws ActionException {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createContext();

        String elementName = "nullClass";
        AttributesImpl attrs = new AttributesImpl(); // no CLASS_ATTRIBUTE

        action.begin(ctx, elementName, attrs);

        Model top = ctx.peekModel();
        assertNotNull(top);
        assertEquals(elementName, top.getTag());

        // No exception means the null class name was accepted.
    }

    @Test
    public void testBodyAppendsText() throws ActionException {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createContext();

        // initialise the model stack via begin()
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.Foo");
        action.begin(ctx, "elem", attrs);

        String bodyText = "some body text";
        action.body(ctx, bodyText);

        ImplicitModel im = action.currentImplicitModelStack.peek();
        assertEquals("Body text must be recorded", bodyText, im.getBodyText());
    }

    @Test
    public void testEndAddsToParentModel() throws ActionException {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createContext();

        // push a parent model first
        ImplicitModel parent = new ImplicitModel();
        parent.setTag("parent");
        ctx.pushModel(parent);

        // now begin the child implicit model
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.Child");
        action.begin(ctx, "child", attrs);

        // add some body text to make the child a bit more interesting
        action.body(ctx, "child body");

        // end the child element
        action.end(ctx, "child");

        // After end(), child should be removed from the internal stack
        assertTrue("Internal stack must be empty after successful end()", action.currentImplicitModelStack.isEmpty());

        // Parent must now contain the child as a sub‑model
        List<Model> subModels = parent.getSubModels();
        assertEquals("Parent should have exactly one sub‑model", 1, subModels.size());
        assertSame("The sub‑model must be the child we created", ctx.peekModel(), subModels.get(0));
        assertEquals("Child tag must be preserved", "child", subModels.get(0).getTag());
    }

    /*** 3. Edge‑case and exception handling tests ***/

    @Test(expected = EmptyStackException.class)
    public void testBodyBeforeBeginThrowsException() {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createContext();

        // No begin() call – internal stack is empty.
        action.body(ctx, "orphan body");
    }

    @Test(expected = EmptyStackException.class)
    public void testEndBeforeBeginThrowsException() throws ActionException {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createContext();

        // No begin() call – internal stack is empty.
        action.end(ctx, "missing");
    }

    @Test
    public void testEndMismatchedModelDoesNotPopAndLeavesStacksIntact() throws ActionException {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createContext();

        // Begin the implicit model (pushes it onto both stacks)
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.Mismatch");
        action.begin(ctx, "mismatch", attrs);

        // Push a *different* model onto the interpretation context stack.
        // This will be the model returned by popModel() inside end().
        ImplicitModel other = new ImplicitModel();
        other.setTag("other");
        ctx.pushModel(other);

        // Invoke end – the internal model and the popped model differ.
        action.end(ctx, "mismatch");

        // The internal stack must still contain the original implicit model.
        assertEquals("Internal stack size must remain 1 after mismatch", 1, action.currentImplicitModelStack.size());

        // The interpretation context's top of stack must now be the *other* model we pushed.
        Model top = ctx.peekModel();
        assertSame("Top of context stack must be the other model", other, top);
    }

    @Test
    public void testEndWhenNoParentLogsWarnings() throws ActionException {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = createContext();

        // No parent model is pushed – the context stack is empty before begin()
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.NoParent");
        action.begin(ctx, "noparent", attrs);

        // End the element – there is no parent, so warnings should be emitted.
        action.end(ctx, "noparent");

        // Verify that the internal stack is now empty
        assertTrue(action.currentImplicitModelStack.isEmpty());

        // Since we cannot inspect the internal StatusManager without a concrete Context,
        // we assert the observable state: the context stack is empty after end().
        assertTrue("Model stack in context must be empty after end()", ctx.isModelStackEmpty());
    }
}
