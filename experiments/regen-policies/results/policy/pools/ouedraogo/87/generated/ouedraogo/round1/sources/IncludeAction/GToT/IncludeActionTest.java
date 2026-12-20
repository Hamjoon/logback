package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.Model;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class IncludeActionTest {

    private IncludeAction action;
    private SaxEventInterpretationContext context;

    @Before
    public void setUp() {
        // Context and SaxEventInterpreter are not needed for the logic we test,
        // therefore we pass nulls to the constructor (the implementation tolerates it).
        this.context = new SaxEventInterpretationContext(null, null);
        this.action = new IncludeAction();
    }

    /**
     * Helper to retrieve the private field {@code includeModel} from the action.
     */
    private IncludeModel getIncludeModel() throws Exception {
        Field f = IncludeAction.class.getDeclaredField("includeModel");
        f.setAccessible(true);
        return (IncludeModel) f.get(action);
    }

    /**
     * Helper to retrieve the private field {@code parentModel} from the action.
     */
    private Model getParentModel() throws Exception {
        Field f = IncludeAction.class.getDeclaredField("parentModel");
        f.setAccessible(true);
        return (Model) f.get(action);
    }

    /**
     * Helper to retrieve the private flag {@code inError} from the action.
     */
    private boolean isInError() throws Exception {
        Field f = IncludeAction.class.getDeclaredField("inError");
        f.setAccessible(true);
        return f.getBoolean(action);
    }

    @Test
    public void testBeginPopulatesIncludeModelWithAllAttributes() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "file", "file", "CDATA", "config.xml");
        attrs.addAttribute("", "url", "url", "CDATA", "http://example.com/config.xml");
        attrs.addAttribute("", "resource", "resource", "CDATA", "my/resource");
        attrs.addAttribute("", "optional", "optional", "CDATA", "true");

        action.begin(context, "include", attrs);

        IncludeModel includeModel = getIncludeModel();

        assertEquals("config.xml", includeModel.getFile());
        assertEquals("http://example.com/config.xml", includeModel.getUrl());
        assertEquals("my/resource", includeModel.getResource());
        assertEquals("true", includeModel.getOptional());
        assertEquals("include", includeModel.getTag());

        // line number should be non‑negative (the static helper returns 0 when no locator)
        assertTrue(includeModel.getLineNumber() >= 0);

        // the model stack must now contain the include model on top
        assertSame(includeModel, context.peekModel());
    }

    @Test
    public void testBeginWithMissingAttributes() throws Exception {
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all
        action.begin(context, "include", attrs);

        IncludeModel includeModel = getIncludeModel();

        assertNull(includeModel.getFile());
        assertNull(includeModel.getUrl());
        assertNull(includeModel.getResource());
        assertNull(includeModel.getOptional());
        assertEquals("include", includeModel.getTag());
    }

    @Test
    public void testEndWhenNoParentDoesNotPopOrAdd() throws Exception {
        // Begin with an empty stack – parentModel will stay null
        AttributesImpl attrs = new AttributesImpl();
        action.begin(context, "include", attrs);

        IncludeModel includeModel = getIncludeModel();

        // Ensure parentModel is null
        assertNull(getParentModel());

        // Call end
        action.end(context, "include");

        // Since there was no parent, the include model should still be on the stack
        assertSame(includeModel, context.peekModel());

        // The include model should not have been added to any parent (nothing to check)
    }

    @Test
    public void testEndWithParentAddsSubModelAndPops() throws Exception {
        // Prepare a parent model and push it onto the stack before calling begin
        Model parent = new Model() {
            // Use an anonymous subclass just to have an instance; all behavior is from Model
        };
        context.pushModel(parent);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "file", "file", "CDATA", "parented.xml");
        action.begin(context, "include", attrs);

        IncludeModel includeModel = getIncludeModel();

        // Verify that parentModel was set correctly
        assertSame(parent, getParentModel());

        // Stack now: bottom=parent, top=includeModel
        assertEquals(2, context.getCopyOfModelStack().size());

        // Call end – should add includeModel to parent and pop it
        action.end(context, "include");

        // After end, top of stack should be the parent again
        assertSame(parent, context.peekModel());

        // Parent should contain the include model as a sub‑model
        List<Model> subs = parent.getSubModels();
        assertEquals(1, subs.size());
        assertSame(includeModel, subs.get(0));
    }

    @Test
    public void testEndWhenInErrorFlagIsSetDoesNothing() throws Exception {
        // Begin normally
        AttributesImpl attrs = new AttributesImpl();
        action.begin(context, "include", attrs);

        // Force the private inError flag to true
        Field f = IncludeAction.class.getDeclaredField("inError");
        f.setAccessible(true);
        f.setBoolean(action, true);

        // Capture the current stack size
        int sizeBefore = context.getCopyOfModelStack().size();

        // Call end – should return immediately
        action.end(context, "include");

        // Stack size must be unchanged
        assertEquals(sizeBefore, context.getCopyOfModelStack().size());

        // Verify that the flag is still true
        assertTrue(isInError());
    }

    @Test
    public void testBeginWhenModelStackIsNotEmptySetsParentModel() throws Exception {
        // Push a dummy model before begin
        Model dummyParent = new Model() {};
        context.pushModel(dummyParent);

        AttributesImpl attrs = new AttributesImpl();
        action.begin(context, "include", attrs);

        // parentModel should be the dummy we pushed
        assertSame(dummyParent, getParentModel());
    }

    @Test
    public void testBeginLineNumberPropagation() throws Exception {
        // The Action base class computes line number from the InterpretationContext's
        // locator. When no locator is set, it returns 0. We verify that the IncludeModel
        // receives the same value.
        AttributesImpl attrs = new AttributesImpl();
        action.begin(context, "include", attrs);
        IncludeModel includeModel = getIncludeModel();
        assertEquals(0, includeModel.getLineNumber());
    }
}
