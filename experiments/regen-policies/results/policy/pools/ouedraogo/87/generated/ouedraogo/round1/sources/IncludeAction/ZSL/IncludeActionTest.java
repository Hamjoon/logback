package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.Model;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class IncludeActionTest {

    private IncludeAction action;
    private SaxEventInterpretationContext ic;

    /** Simple subclass that captures warnings issued by the Action */
    private static class TestableIncludeAction extends IncludeAction {
        String lastWarnMessage;

        @Override
        protected void addWarn(String msg) {
            this.lastWarnMessage = msg;
        }

        void reset() {
            lastWarnMessage = null;
        }
    }

    @Before
    public void setUp() {
        // SaxEventInterpretationContext constructor accepts (Context, SaxEventInterpreter)
        // Both can be null for the purpose of stack manipulation tests.
        ic = new SaxEventInterpretationContext(null, null);
        action = new TestableIncludeAction();
    }

    /** Helper to set a private field via reflection */
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Helper to get a private field via reflection */
    private Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testBeginPopulatesIncludeModel() throws Exception {
        AttributesImpl atts = new AttributesImpl();
        atts.addAttribute("", "file", "file", "CDATA", "config.xml");
        atts.addAttribute("", "url", "url", "CDATA", "http://example.com/config.xml");
        atts.addAttribute("", "resource", "resource", "CDATA", "myResource");
        atts.addAttribute("", "optional", "optional", "CDATA", "true");

        // No parent model on the stack
        assertTrue(ic.isModelStackEmpty());

        action.begin(ic, "include", atts);

        // After begin, includeModel should be on stack
        Model top = ic.peekModel();
        assertNotNull(top);
        assertTrue(top instanceof IncludeModel);
        IncludeModel includeModel = (IncludeModel) top;

        // Verify attributes were transferred
        assertEquals("config.xml", includeModel.getFile());
        assertEquals("http://example.com/config.xml", includeModel.getUrl());
        assertEquals("myResource", includeModel.getResource());
        assertEquals("true", includeModel.getOptional());

        // Verify line number was set (non‑negative, implementation dependent)
        assertTrue(includeModel.getLineNumber() >= 0);

        // Verify parentModel is null because stack was empty before begin
        Object parent = getPrivateField(action, "parentModel");
        assertNull(parent);
    }

    @Test
    public void testBeginWithExistingParentModel() throws Exception {
        // Push a dummy parent model onto the stack before begin
        Model parent = new Model();
        ic.pushModel(parent);
        assertFalse(ic.isModelStackEmpty());

        AttributesImpl atts = new AttributesImpl();
        atts.addAttribute("", "file", "file", "CDATA", "parent.xml");
        // only file attribute, others null
        action.begin(ic, "include", atts);

        // parentModel should be set to the model we pushed
        Object parentField = getPrivateField(action, "parentModel");
        assertSame(parent, parentField);

        // includeModel should be on top of the stack
        Model top = ic.peekModel();
        assertTrue(top instanceof IncludeModel);
        IncludeModel inc = (IncludeModel) top;
        assertEquals("parent.xml", inc.getFile());
        assertNull(inc.getUrl());
        assertNull(inc.getResource());
    }

    @Test
    public void testEndAddsSubModelWhenParentExists() throws Exception {
        // Setup parent model and push it
        Model parent = new Model();
        ic.pushModel(parent);

        // Begin to create includeModel and push it
        AttributesImpl atts = new AttributesImpl();
        atts.addAttribute("", "resource", "resource", "CDATA", "someResource");
        action.begin(ic, "include", atts);

        // Ensure stack order: parent (bottom), includeModel (top)
        assertEquals(2, ic.getCopyOfModelStack().size());

        // Call end – should add includeModel to parent and pop it
        action.end(ic, "include");

        // After end, stack should contain only the parent
        assertEquals(1, ic.getCopyOfModelStack().size());
        assertSame(parent, ic.peekModel());

        // Parent should now contain the includeModel as a sub‑model
        List<Model> subs = parent.getSubModels();
        assertEquals(1, subs.size());
        assertTrue(subs.get(0) instanceof IncludeModel);
        IncludeModel inc = (IncludeModel) subs.get(0);
        assertEquals("someResource", inc.getResource());
    }

    @Test
    public void testEndWhenNoParentDoesNotPop() throws Exception {
        // No parent model on the stack
        assertTrue(ic.isModelStackEmpty());

        // Begin creates includeModel and pushes it
        AttributesImpl atts = new AttributesImpl();
        atts.addAttribute("", "file", "file", "CDATA", "lonely.xml");
        action.begin(ic, "include", atts);

        // Stack size should be 1
        assertEquals(1, ic.getCopyOfModelStack().size());

        // End should not pop because parentModel is null
        action.end(ic, "include");

        // Stack size remains 1 and top is still the includeModel
        assertEquals(1, ic.getCopyOfModelStack().size());
        Model top = ic.peekModel();
        assertTrue(top instanceof IncludeModel);
        assertEquals("lonely.xml", ((IncludeModel) top).getFile());
    }

    @Test
    public void testEndMismatchedModelLogsWarning() throws Exception {
        // Begin to push includeModel
        AttributesImpl atts = new AttributesImpl();
        action.begin(ic, "include", atts);

        // Push another model on top to cause mismatch
        Model other = new Model();
        ic.pushModel(other);

        // Reset captured warning
        ((TestableIncludeAction) action).reset();

        // Call end – should detect mismatch and log warnings
        action.end(ic, "include");

        // Verify that a warning was recorded
        String warn = ((TestableIncludeAction) action).lastWarnMessage;
        assertNotNull("Expected a warning message", warn);
        assertThat(warn, Matchers.containsString("The object at the of the stack is not the model"));
    }

    @Test
    public void testEndWhenInErrorFlagIsSetDoesNothing() throws Exception {
        // Begin normally
        AttributesImpl atts = new AttributesImpl();
        action.begin(ic, "include", atts);

        // Set the private inError flag to true
        setPrivateField(action, "inError", true);

        // Capture warning state before calling end
        ((TestableIncludeAction) action).reset();

        // Call end – should return immediately without warnings or stack changes
        action.end(ic, "include");

        // No warning should have been recorded
        assertNull(((TestableIncludeAction) action).lastWarnMessage);

        // Stack should still contain the includeModel (no pop)
        assertEquals(1, ic.getCopyOfModelStack().size());
        assertTrue(ic.peekModel() instanceof IncludeModel);
    }
}
