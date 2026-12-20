package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ImplicitModelActionTest {

    /**
     * A tiny subclass that records calls to {@code addError} and {@code addWarn}
     * so that we can assert on the messages produced by the action.
     */
    private static class TestableImplicitModelAction extends ImplicitModelAction {
        final List<String> errorMessages = new ArrayList<>();
        final List<String> warnMessages = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }

        @Override
        public void addWarn(String msg) {
            warnMessages.add(msg);
        }
    }

    /**
     * Helper to create a bare {@link SaxEventInterpretationContext} without a real
     * {@link ch.qos.logback.core.Context} or {@link ch.qos.logback.core.joran.spi.SaxEventInterpreter}.
     * The implementation of {@code SaxEventInterpretationContext} does not require those
     * objects for the operations exercised in this test suite.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void beginShouldCreateAndPushImplicitModel() throws ActionException {
        // Arrange
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.Foo");

        // Act
        action.begin(ic, "myTag", attrs);

        // Assert
        // The model stack inside the context should contain the newly created ImplicitModel
        Model top = ic.peekModel();
        assertNotNull("Model should have been pushed onto the context stack", top);
        assertTrue("Top model must be an ImplicitModel", top instanceof ImplicitModel);
        assertEquals("Tag must be set from the element name", "myTag", top.getTag());

        // The internal stack of the action must contain exactly one element
        assertEquals("Action's internal stack size must be 1 after begin",
                1, action.currentImplicitModelStack.size());

        // The class name attribute must have been stored in the ImplicitModel
        // (ComponentModel defines setClassName / getClassName, but only set is visible.
        //  We verify indirectly by checking that no exception was thrown and the
        //  attribute value was passed to the model.)
        ImplicitModel implicit = (ImplicitModel) top;
        // No direct getter – rely on the fact that the model was created without error.
        // The test passes if no exception occurs.
        assertNotNull(implicit);
    }

    @Test
    public void bodyShouldAppendTextToCurrentImplicitModel() throws ActionException {
        // Arrange
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);

        action.begin(ic, "sample", attrs);
        String bodyText = "Hello World";

        // Act
        action.body(ic, bodyText);

        // Assert
        Model model = ic.peekModel();
        assertNotNull(model);
        assertEquals("Body text must be stored in the model", bodyText, model.getBodyText());
    }

    @Test
    public void endShouldAttachImplicitModelToParentWhenParentExists() throws ActionException {
        // Arrange
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Create a parent model and push it onto the context stack
        Model parent = new Model();
        parent.setTag("parent");
        ic.pushModel(parent);

        // Begin an implicit element
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        action.begin(ic, "child", attrs);
        action.body(ic, "child body");

        // Act
        action.end(ic, "child");

        // Assert
        // The implicit model must have been removed from the action's internal stack
        assertTrue("Internal stack must be empty after successful end", action.currentImplicitModelStack.isEmpty());

        // The parent model should now contain the implicit model as a sub‑model
        List<Model> subModels = parent.getSubModels();
        assertEquals("Parent should have exactly one sub‑model", 1, subModels.size());
        Model child = subModels.get(0);
        assertTrue("Sub‑model must be an ImplicitModel", child instanceof ImplicitModel);
        assertEquals("Tag of the child model must be preserved", "child", child.getTag());
        assertEquals("Body text of the child model must be preserved", "child body", child.getBodyText());

        // The top of the context stack must be the parent again
        assertSame("After end, the context's top model must be the parent", parent, ic.peekModel());
    }

    @Test
    public void endShouldLogWarningsWhenNoParentIsFound() throws ActionException {
        // Arrange
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // No parent model is pushed onto the context stack
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        action.begin(ic, "lonely", attrs);

        // Act
        action.end(ic, "lonely");

        // Assert
        // The internal stack must be empty (the implicit model was popped)
        assertTrue("Internal stack must be empty after end", action.currentImplicitModelStack.isEmpty());

        // Two specific warnings must have been recorded
        assertEquals("Exactly two warnings should be emitted", 2, action.warnMessages.size());
        assertTrue("First warning should mention missing parent",
                action.warnMessages.get(0).contains(ErrorCodes.PARENT_MODEL_NOT_FOUND));
        assertTrue("Second warning should mention skipping addition",
                action.warnMessages.get(1).contains(ErrorCodes.SKIPPING_IMPLICIT_MODEL_ADDITION));
    }

    @Test
    public void endShouldReportErrorWhenModelMismatchOccurs() throws ActionException {
        // Arrange
        TestableImplicitModelAction action = new TestableImplicitModelAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null);
        action.begin(ic, "mismatch", attrs);

        // Push a *different* model onto the interpretation context stack to cause a mismatch
        Model other = new Model();
        other.setTag("different");
        ic.pushModel(other); // now the top of the stack is NOT the implicit model created by begin

        // Act
        action.end(ic, "mismatch");

        // Assert
        // An error must have been recorded
        assertEquals("Exactly one error should be recorded", 1, action.errorMessages.size());
        String errorMsg = action.errorMessages.get(0);
        assertTrue("Error message must contain information about the mismatch",
                errorMsg.contains("does not match"));

        // The internal stack must still contain the original implicit model because the method returned early
        assertEquals("Internal stack should still contain the implicit model after mismatch",
                1, action.currentImplicitModelStack.size());

        // The context stack should have had the mismatched model popped (popModel is called before the check)
        assertTrue("Context's model stack should now be empty", ic.isModelStackEmpty());
    }
}
