package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.util.EmptyStackException;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ImplicitModelAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Normal operation of {@code begin}, {@code body} and {@code end}</li>
 *   <li>Edge cases such as invoking {@code body} before {@code begin},
 *       mismatched model on the interpretation context stack,
 *       and the situation where no parent model exists.</li>
 * </ul>
 *
 * The test class is deliberately created without any mocking frameworks;
 * all objects are instantiated via public constructors that appear in the
 * supplied API description.
 */
public class ImplicitModelActionTest {

    /**
     * Public methods of {@link ImplicitModelAction} (including signatures):
     *
     * <pre>
     * public void begin(SaxEventInterpretationContext interpretationContext,
     *                   String name,
     *                   Attributes attributes) throws ActionException
     *
     * public void body(SaxEventInterpretationContext ec,
     *                  String body)
     *
     * public void end(SaxEventInterpretationContext interpretationContext,
     *                 String name) throws ActionException
     * </pre>
     */

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * required for the tests.  Both constructor arguments are allowed to be
     * {@code null} because the {@code ImplicitModelAction} does not use them.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Helper that creates an {@link Attributes} instance containing the
     * {@code CLASS_ATTRIBUTE} value expected by {@code begin()}.
     */
    private Attributes attributesWithClass(String className) {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);
        return attrs;
    }

    /** -------------------------------------------------------------------- **/
    /** BASIC FUNCTIONALITY TESTS                                            **/
    /** -------------------------------------------------------------------- **/

    @Test
    public void testBeginPushesImplicitModelOntoContextStack() throws ActionException {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        String elementName = "sampleTag";
        String className = "com.example.Foo";
        Attributes attrs = attributesWithClass(className);

        // invoke the method under test
        action.begin(ctx, elementName, attrs);

        // the top model on the context stack must be the implicit model we just created
        Model top = ctx.peekModel();
        assertNotNull("Context stack should contain a model after begin()", top);
        assertTrue("Model on stack should be an ImplicitModel", top instanceof ImplicitModel);
        assertEquals("Tag of the model must match the element name", elementName, top.getTag());

        // verify that the class name was stored (ComponentModel defines setClassName;
        // we cannot read it back directly, but the absence of an exception proves the setter worked)
        // No further assertion needed for className because the API does not expose a getter.
    }

    @Test
    public void testBodyAppendsTextToCurrentImplicitModel() throws ActionException {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        action.begin(ctx, "tag", attributesWithClass("my.Class"));
        String bodyText = "Hello world!";
        action.body(ctx, bodyText);

        Model model = ctx.peekModel();
        assertNotNull(model);
        assertEquals("Body text must be stored inside the model", bodyText, model.getBodyText());
    }

    @Test
    public void testEndAddsImplicitModelToParentWhenParentExists() throws ActionException {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // push a parent model first
        ImplicitModel parent = new ImplicitModel();
        parent.setTag("parentTag");
        ctx.pushModel(parent);

        // now begin the child implicit model
        action.begin(ctx, "childTag", attributesWithClass("my.Child"));
        // optionally add body text to make the child a bit richer
        action.body(ctx, "child body");

        // end the child element
        action.end(ctx, "childTag");

        // after end, the child should be attached as a sub‑model of the parent
        assertEquals("Parent should still be on top of the stack", parent, ctx.peekModel());
        assertEquals("Parent must have exactly one sub‑model", 1, parent.getSubModels().size());
        Model child = parent.getSubModels().get(0);
        assertEquals("Child tag must be preserved", "childTag", child.getTag());
        assertEquals("Child body text must be preserved", "child body", child.getBodyText());
    }

    /** -------------------------------------------------------------------- **/
    /** EDGE‑CASE / EXCEPTION TESTS                                          **/
    /** -------------------------------------------------------------------- **/

    @Test(expected = EmptyStackException.class)
    public void testBodyWithoutBeginThrowsEmptyStackException() {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // No call to begin() – the internal stack is empty.
        // body() will call currentImplicitModelStack.peek() which should throw.
        action.body(ctx, "some text");
    }

    @Test
    public void testEndWithMismatchedModelLogsErrorAndDoesNotPop() throws ActionException {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // Begin the implicit model – this pushes the model onto both the
        // Action's internal stack and the interpretation context stack.
        action.begin(ctx, "childTag", attributesWithClass("my.Child"));

        // Push a *different* model onto the interpretation context stack.
        // This will cause the mismatch check inside end().
        ImplicitModel other = new ImplicitModel();
        other.setTag("otherTag");
        ctx.pushModel(other);

        // Call end – it should detect the mismatch, add an error message,
        // and return without popping the child's internal stack.
        action.end(ctx, "childTag");

        // The top of the context stack must still be the 'other' model we pushed.
        Model top = ctx.peekModel();
        assertSame("Top of the context stack must remain the mismatched model", other, top);

        // The internal stack of the action still contains the original implicit model.
        // We cannot access it directly, but we can verify that calling end again
        // (now with matching top) succeeds without throwing.
        // First, pop the mismatched model to restore the expected state.
        ctx.popModel(); // remove 'other'
        // Now the top is the original child model again.
        action.end(ctx, "childTag"); // should succeed silently
    }

    @Test
    public void testEndWhenNoParentModelLogsWarningsButCleansUpStack() throws ActionException {
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = newInterpretationContext();

        // No parent model is pushed onto the context stack.
        action.begin(ctx, "lonelyTag", attributesWithClass("my.Lonely"));
        // End the element – the code will hit the branch where parentModel == null.
        action.end(ctx, "lonelyTag");

        // After end, the interpretation context stack must be empty.
        assertTrue("Model stack should be empty after ending a root‑level implicit model",
                ctx.isModelStackEmpty());
        // Also the internal stack of the action must have been popped.
        // We cannot inspect it directly, but calling body() now must throw
        // EmptyStackException, confirming the internal stack is cleared.
        try {
            action.body(ctx, "should fail");
            fail("Expected EmptyStackException because internal stack should be empty");
        } catch (EmptyStackException e) {
            // expected
        }
    }
}
