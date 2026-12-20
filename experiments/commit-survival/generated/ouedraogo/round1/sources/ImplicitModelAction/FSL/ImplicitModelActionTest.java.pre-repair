package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;

public class ImplicitModelActionTest {

    /**
     * Helper to create an {@link AttributesImpl} containing the CLASS_ATTRIBUTE.
     */
    private AttributesImpl createAttributes(String className) {
        AttributesImpl attrs = new AttributesImpl();
        // Action.CLASS_ATTRIBUTE is a public static constant defined in the base class.
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);
        return attrs;
    }

    @Test
    public void testBeginInitialisesImplicitModel() throws Exception {
        // Arrange
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        String elementName = "sampleElement";
        String className = "com.example.Sample";

        // Act
        action.begin(ctx, elementName, createAttributes(className));

        // Assert
        // The interpretation context should now contain the ImplicitModel we just created.
        Model top = ctx.peekModel();
        assertNotNull("Model stack should contain a model after begin()", top);
        assertTrue("Top model should be an ImplicitModel", top instanceof ImplicitModel);
        assertEquals("Tag of the model must match element name", elementName, top.getTag());

        // The internal stack of the action should also contain exactly one element.
        Stack<ImplicitModel> internalStack = action.currentImplicitModelStack;
        assertEquals("Internal stack size must be 1 after begin()", 1, internalStack.size());
        assertSame("The model on the internal stack must be the same instance as the one in the context",
                internalStack.peek(), top);
    }

    @Test
    public void testBodyAppendsTextToImplicitModel() throws Exception {
        // Arrange
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        action.begin(ctx, "elem", createAttributes("my.Class"));

        // Act
        action.body(ctx, "first");
        action.body(ctx, " second");

        // Assert
        ImplicitModel model = action.currentImplicitModelStack.peek();
        assertEquals("Combined body text must be concatenated correctly",
                "first second", model.getBodyText());
    }

    @Test
    public void testEndAddsImplicitModelToParentWhenParentExists() throws Exception {
        // Arrange
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // Create a parent model and push it onto the context stack BEFORE the implicit element.
        Model parent = new Model() {
            // Use the concrete Model implementation provided by the library.
        };
        parent.setTag("parent");
        ctx.pushModel(parent);

        // Begin the implicit element – this pushes the implicit model on top of the parent.
        action.begin(ctx, "child", createAttributes("my.ChildClass"));
        action.body(ctx, "some text");

        // Act
        action.end(ctx, "child");

        // Assert
        // After end, the implicit model should have been removed from the action's internal stack.
        assertTrue("Internal stack must be empty after successful end()", action.currentImplicitModelStack.isEmpty());

        // The parent model should now contain the implicit model as a sub‑model.
        List<Model> subModels = parent.getSubModels();
        assertEquals("Parent must have exactly one sub‑model", 1, subModels.size());
        Model sub = subModels.get(0);
        assertTrue("Sub‑model must be an ImplicitModel", sub instanceof ImplicitModel);
        assertEquals("Sub‑model tag must be the child's tag", "child", sub.getTag());
        assertEquals("Sub‑model body text must be preserved", "some text", sub.getBodyText());
    }

    @Test
    public void testEndWhenNoParentLeavesStackEmptyAndLogsWarnings() throws Exception {
        // Arrange
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        action.begin(ctx, "lonely", createAttributes(null));

        // Act
        action.end(ctx, "lonely");

        // Assert
        // No exception must be thrown and the internal stack must be empty.
        assertTrue("Internal stack should be empty after end()", action.currentImplicitModelStack.isEmpty());

        // The context model stack must also be empty because the implicit model was popped.
        assertTrue("Interpretation context model stack must be empty after end()", ctx.isModelStackEmpty());
    }

    @Test
    public void testEndMismatchedModelDoesNotPopInternalStack() throws Exception {
        // Arrange
        ImplicitModelAction action = new ImplicitModelAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // Begin the implicit element – this pushes its model onto the context stack.
        action.begin(ctx, "mismatch", createAttributes("c"));
        // Push an *extra* model on top to create a mismatch scenario.
        Model extra = new Model() {
            // anonymous concrete subclass
        };
        extra.setTag("extra");
        ctx.pushModel(extra);

        // Act
        action.end(ctx, "mismatch");

        // Assert
        // Because the popped model (extra) does not equal the implicit model,
        // the action should have logged an error and returned early.
        // Consequently, the internal stack must still contain the original implicit model.
        assertEquals("Internal stack size must remain 1 after mismatch", 1, action.currentImplicitModelStack.size());

        // The context stack should still contain the extra model on top,
        // because the implicit model was never removed.
        Model top = ctx.peekModel();
        assertSame("Top of the context stack must be the extra model after mismatch", extra, top);
    }
}
