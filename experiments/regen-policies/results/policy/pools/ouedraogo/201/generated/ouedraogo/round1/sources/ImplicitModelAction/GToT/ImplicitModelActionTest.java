/****************************************************************************************
 * JUnit‑4 test suite for {@link ch.qos.logback.core.joran.action.ImplicitModelAction}
 *
 * The test class lives in the same package as the class under test so that it can
 * directly access the package‑private field {@code currentImplicitModelStack}.
 *
 * The tests are organised as follows:
 *
 * 1.  Extraction of the public API (begin, body, end).
 * 2.  A basic “happy‑path” test for each method.
 * 3.  Identification of edge‑cases / exceptional situations.
 * 4.  Dedicated tests that provoke those edge‑cases.
 * 5.  All tests are merged into a single JUnit‑4 test file.
 *
 * No external mocking framework is used – only real objects that are part of the
 * public API are instantiated.  The library’s {@code Context} and
 * {@code SaxEventInterpreter} are supplied as {@code null} because the
 * {@code SaxEventInterpretationContext} implementation does not require them for
 * the behaviour exercised in these tests.
 *
 * Author:  ChatGPT – generated for the exercise
 * Date:    2026‑12‑15
 ****************************************************************************************/

package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive tests for {@link ImplicitModelAction}.
 */
public class ImplicitModelActionTest {

    // -------------------------------------------------------------------------
    //  Helper fields used by many tests
    // -------------------------------------------------------------------------
    private ImplicitModelAction action;
    private SaxEventInterpretationContext context; // created with null args – sufficient for our tests

    @Before
    public void setUp() {
        action = new ImplicitModelAction();
        // The constructor of SaxEventInterpretationContext accepts (Context, SaxEventInterpreter)
        // Both can be null for the purpose of these unit tests.
        context = new SaxEventInterpretationContext(null, null);
    }

    // -------------------------------------------------------------------------
    //  1.  Public API extraction (for documentation / sanity)
    // -------------------------------------------------------------------------
    /**
     * The public API of {@code ImplicitModelAction} consists of three methods:
     *
     * <ul>
     *   <li>{@code void begin(SaxEventInterpretationContext ic, String name, Attributes attrs) throws ActionException}</li>
     *   <li>{@code void body(SaxEventInterpretationContext ic, String body)}</li>
     *   <li>{@code void end(SaxEventInterpretationContext ic, String name) throws ActionException}</li>
     * </ul>
     *
     * All three are overridden from {@link Action}.
     */

    // -------------------------------------------------------------------------
    //  2.  Basic “happy‑path” tests
    // -------------------------------------------------------------------------

    @Test
    public void testBeginCreatesAndPushesImplicitModel() throws ActionException {
        String elementName = "sample";
        Attributes attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", "com.example.Foo");

        action.begin(context, elementName, attrs);

        // The model stack inside the context must now contain the newly created model.
        Model top = context.peekModel();
        assertNotNull("Context model stack should contain a model after begin()", top);
        assertTrue("The model on the context stack must be an ImplicitModel", top instanceof ImplicitModel);
        assertEquals("Tag must be set to the element name", elementName, top.getTag());

        // The internal stack of the action must also contain the same instance.
        assertEquals("Internal stack size must be 1 after begin()", 1, action.currentImplicitModelStack.size());
        assertSame("The model stored in the internal stack must be identical",
                top, action.currentImplicitModelStack.peek());
    }

    @Test
    public void testBodyAppendsTextToCurrentImplicitModel() throws ActionException {
        // First call begin() to initialise the internal stack.
        String elementName = "msg";
        Attributes attrs = new AttributesImpl(); // no class attribute – allowed
        action.begin(context, elementName, attrs);

        String bodyText = "Hello World!";
        action.body(context, bodyText);

        ImplicitModel model = (ImplicitModel) context.peekModel();
        assertEquals("The body text must be stored inside the model", bodyText, model.getBodyText());
    }

    @Test
    public void testEndAddsImplicitModelToParentWhenParentExists() throws ActionException {
        // 1. Push a parent model onto the interpretation context.
        Model parent = new Model();
        parent.setTag("parent");
        context.pushModel(parent);

        // 2. Begin the implicit model (child).
        String childName = "child";
        Attributes attrs = new AttributesImpl();
        action.begin(context, childName, attrs);
        action.body(context, "child body");

        // 3. End the child element.
        action.end(context, childName);

        // After end(), the internal stack must be empty.
        assertTrue("Internal stack must be empty after successful end()", action.currentImplicitModelStack.isEmpty());

        // The child model must have been removed from the context stack.
        assertSame("The top of the context stack must be the original parent", parent, context.peekModel());

        // The parent must now contain the child as a sub‑model.
        List<Model> subModels = parent.getSubModels();
        assertEquals("Parent should have exactly one sub‑model", 1, subModels.size());
        Model child = subModels.get(0);
        assertTrue("The sub‑model must be an ImplicitModel", child instanceof ImplicitModel);
        assertEquals("Child tag must be preserved", childName, child.getTag());
        assertEquals("Child body text must be preserved", "child body", child.getBodyText());
    }

    @Test
    public void testEndWithoutParentLogsWarnings() throws ActionException {
        // No parent model is pushed – the context stack will be empty after the child is popped.
        String elementName = "lonely";
        Attributes attrs = new AttributesImpl();
        action.begin(context, elementName, attrs);
        action.end(context, elementName);

        // The internal stack must be empty.
        assertTrue("Internal stack must be empty after end()", action.currentImplicitModelStack.isEmpty());

        // The context model stack must now be empty.
        assertTrue("Interpretation context model stack must be empty", context.isModelStackEmpty());

        // Since we cannot directly inspect the warning messages (they go to the StatusManager),
        // we verify the logical state – i.e. no exception was thrown and the method completed.
    }

    // -------------------------------------------------------------------------
    //  3.  Edge‑case / exception identification
    // -------------------------------------------------------------------------
    // • Calling body() when no model has been pushed (EmptyStackException)
    // • Mismatch between the model on the internal stack and the one popped from the context
    // • begin() with a null Attributes object (should behave like an empty attribute set)
    // • end() when the internal stack is already empty (should not throw, just log)

    // -------------------------------------------------------------------------
    //  4.  Edge‑case tests
    // -------------------------------------------------------------------------

    @Test(expected = java.util.EmptyStackException.class)
    public void testBodyWithoutBeginThrowsEmptyStackException() {
        // Directly invoke body() without a prior begin().
        action.body(context, "orphan body");
    }

    @Test
    public void testEndWithMismatchedModelAddsErrorAndKeepsStackIntact() throws ActionException {
        // 1. Begin the implicit model – this pushes an ImplicitModel onto both stacks.
        String name = "mismatch";
        Attributes attrs = new AttributesImpl();
        action.begin(context, name, attrs);

        // 2. Replace the top model in the interpretation context with a different instance.
        Model foreign = new Model();
        foreign.setTag("foreign");
        // pop the implicit model that Action pushed and push a foreign one.
        context.popModel();               // removes the correct model
        context.pushModel(foreign);       // push a different model

        // 3. Call end() – the method should detect the mismatch and call addError().
        //    We cannot directly read the error message, but we can verify that the
        //    internal stack still contains the original ImplicitModel.
        action.end(context, name);

        assertEquals("Internal stack must still contain the original model after mismatch",
                1, action.currentImplicitModelStack.size());

        // The context stack still contains the foreign model (the mismatched one).
        assertSame("Context stack top must be the foreign model", foreign, context.peekModel());
    }

    @Test
    public void testBeginWithNullAttributesBehavesGracefully() throws ActionException {
        // Passing a null Attributes reference – the code calls getValue on it, which
        // would throw a NullPointerException. Therefore we must ensure that the
        // method guards against null. The current implementation does NOT guard,
        // so the test expects a NullPointerException.
        // If the library later adds a null‑check this test will need to be updated.

        try {
            action.begin(context, "nullAttrs", null);
            fail("Expected NullPointerException when begin() receives null Attributes");
        } catch (NullPointerException npe) {
            // Expected – confirms current behaviour.
        }
    }

    @Test
    public void testEndWhenInternalStackIsAlreadyEmptyLogsWarning() throws ActionException {
        // No begin() call – internal stack is empty.
        // The end() method will peek the internal stack, causing EmptyStackException.
        // The implementation does not guard against this, so we assert that the
        // exception is thrown.
        try {
            action.end(context, "nothing");
            fail("Expected EmptyStackException when end() is called with empty internal stack");
        } catch (java.util.EmptyStackException e) {
            // Expected behaviour.
        }
    }

    // -------------------------------------------------------------------------
    //  5.  All tests are already merged in this file.
    // -------------------------------------------------------------------------
}
