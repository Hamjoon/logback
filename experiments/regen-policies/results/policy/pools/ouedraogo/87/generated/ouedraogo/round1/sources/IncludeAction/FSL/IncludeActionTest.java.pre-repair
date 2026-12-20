package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class IncludeActionTest {

    /**
     * Helper to create a SaxEventInterpretationContext with a minimal (null) context
     * and interpreter. The implementation of SaxEventInterpretationContext does not
     * require a non‑null interpreter for the operations we test (model stack handling).
     */
    private SaxEventInterpretationContext createContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Helper to retrieve a package‑private field via reflection.
     */
    private static <T> T getField(Object target, String name, Class<T> type) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return type.cast(f.get(target));
    }

    /**
     * Helper to set a package‑private field via reflection.
     */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testBeginPopulatesIncludeModelAttributesAndLineNumber() throws Exception {
        // Arrange
        IncludeAction action = new IncludeAction();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "file", "file", "CDATA", "myConfig.xml");
        attrs.addAttribute("", "url", "url", "CDATA", "http://example.com/conf.xml");
        attrs.addAttribute("", "resource", "resource", "CDATA", "myResource");
        attrs.addAttribute("", "optional", "optional", "CDATA", "true");

        SaxEventInterpretationContext ctx = createContext();

        // Act
        action.begin(ctx, "include", attrs);

        // Assert
        IncludeModel includeModel = getField(action, "includeModel", IncludeModel.class);
        assertNotNull("includeModel should be created", includeModel);
        assertEquals("myConfig.xml", includeModel.getFile());
        assertEquals("http://example.com/conf.xml", includeModel.getUrl());
        assertEquals("myResource", includeModel.getResource());
        assertEquals("true", includeModel.getOptional());
        assertEquals("include", includeModel.getTag());

        // line number is set by Action.getLineNumber – we only assert that it is non‑negative
        int lineNumber = includeModel.getLineNumber();
        assertTrue("Line number should be >= 0", lineNumber >= 0);

        // The model stack must now contain the IncludeModel on top
        Model top = ctx.peekModel();
        assertSame("Top of the stack must be the IncludeModel", includeModel, top);
    }

    @Test
    public void testBeginDetectsParentModelWhenStackNotEmpty() throws Exception {
        // Arrange
        IncludeAction action = new IncludeAction();

        // Create a dummy parent model and push it onto the stack
        Model parent = new Model() { };
        SaxEventInterpretationContext ctx = createContext();
        ctx.pushModel(parent);

        AttributesImpl attrs = new AttributesImpl(); // no attributes needed for this test

        // Act
        action.begin(ctx, "include", attrs);

        // Assert
        Model parentFromAction = getField(action, "parentModel", Model.class);
        assertSame("parentModel should be the model that was on the stack before begin", parent, parentFromAction);
    }

    @Test
    public void testEndAddsIncludeModelToParentAndPopsIt() throws Exception {
        // Arrange
        IncludeAction action = new IncludeAction();

        // parent model
        Model parent = new Model() { };
        SaxEventInterpretationContext ctx = createContext();
        ctx.pushModel(parent);

        // begin will push the include model
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "file", "file", "CDATA", "parent.xml");
        action.begin(ctx, "include", attrs);

        // Verify stack size before end
        assertEquals("Stack size before end should be 2", 2, ctx.getCopyOfModelStack().size());

        // Act
        action.end(ctx, "include");

        // Assert
        // The include model should now be a sub‑model of the parent
        List<Model> subModels = parent.getSubModels();
        assertEquals("Parent should have exactly one sub‑model", 1, subModels.size());

        IncludeModel includeModel = getField(action, "includeModel", IncludeModel.class);
        assertSame("The sub‑model must be the includeModel created in begin()", includeModel, subModels.get(0));

        // The include model must have been popped from the stack, leaving only the parent
        assertEquals("Stack size after end should be 1 (only parent)", 1, ctx.getCopyOfModelStack().size());
        assertSame("Top of the stack after end should be the original parent", parent, ctx.peekModel());
    }

    @Test
    public void testEndWhenNoParentDoesNotPopOrAdd() throws Exception {
        // Arrange
        IncludeAction action = new IncludeAction();

        // Context with an empty model stack
        SaxEventInterpretationContext ctx = createContext();

        // Begin will push the include model onto the empty stack
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "file", "file", "CDATA", "lonely.xml");
        action.begin(ctx, "include", attrs);

        // Verify there is exactly one model on the stack
        assertEquals("Stack size after begin should be 1", 1, ctx.getCopyOfModelStack().size());

        // Act
        action.end(ctx, "include");

        // Assert
        // Stack should still contain the include model because there was no parent to pop it
        assertEquals("Stack size after end with no parent should remain 1", 1, ctx.getCopyOfModelStack().size());
        Model top = ctx.peekModel();
        IncludeModel includeModel = getField(action, "includeModel", IncludeModel.class);
        assertSame("Top of the stack must still be the includeModel", includeModel, top);
    }

    @Test
    public void testEndWhenInErrorFlagIsSetDoesNothing() throws Exception {
        // Arrange
        IncludeAction action = new IncludeAction();

        // Push a dummy parent so that end would normally modify the stack
        Model parent = new Model() { };
        SaxEventInterpretationContext ctx = createContext();
        ctx.pushModel(parent);

        // Begin the include action (pushes includeModel)
        AttributesImpl attrs = new AttributesImpl();
        action.begin(ctx, "include", attrs);

        // Force the error flag
        setField(action, "inError", Boolean.TRUE);

        // Capture current stack size
        int sizeBeforeEnd = ctx.getCopyOfModelStack().size();

        // Act
        action.end(ctx, "include");

        // Assert
        // Stack must be unchanged
        assertEquals("Stack size must be unchanged when inError is true", sizeBeforeEnd, ctx.getCopyOfModelStack().size());

        // Parent must not have received a sub‑model
        assertTrue("Parent must have no sub‑models when inError is true", parent.getSubModels().isEmpty());
    }

    @Test
    public void testEndLogsWarningWhenModelStackCorrupted() throws Exception {
        // This test verifies that the warning path is exercised when the model on the
        // top of the stack is not the IncludeModel that was pushed. We cannot capture
        // the log output without a mock StatusManager, but we can verify that the
        // method completes without throwing and that the parent still receives the
        // includeModel (because the code only adds a warning, it still proceeds to
        // add the sub‑model if a parent exists).

        // Arrange
        IncludeAction action = new IncludeAction();

        // Create a parent and push it
        Model parent = new Model() { };
        SaxEventInterpretationContext ctx = createContext();
        ctx.pushModel(parent);

        // Begin the action – this pushes the IncludeModel
        AttributesImpl attrs = new AttributesImpl();
        action.begin(ctx, "include", attrs);

        // Corrupt the stack: replace the top element with a different Model instance
        Model bogus = new Model() { };
        ctx.popModel();               // remove the correct IncludeModel
        ctx.pushModel(bogus);         // push the bogus model

        // Act
        action.end(ctx, "include");   // should detect the mismatch and log a warning

        // Assert
        // The parent should still have the original includeModel as a sub‑model
        IncludeModel includeModel = getField(action, "includeModel", IncludeModel.class);
        List<Model> subs = parent.getSubModels();
        assertEquals("Parent should have exactly one sub‑model even after mismatch", 1, subs.size());
        assertSame("Sub‑model must be the IncludeModel created in begin()", includeModel, subs.get(0));
    }
}
