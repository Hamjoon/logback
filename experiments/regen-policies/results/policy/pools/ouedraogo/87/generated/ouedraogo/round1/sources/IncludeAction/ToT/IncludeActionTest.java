package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.junit.Before;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IncludeActionTest {

    private IncludeAction includeAction;
    private SaxEventInterpretationContext ic;
    private Context mockContext;
    private SaxEventInterpreter mockInterpreter;

    @Before
    public void setUp() {
        includeAction = new IncludeAction();
        mockContext = Mockito.mock(Context.class);
        mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Helper that creates a mock {@link Attributes} containing the supplied
     * values for the three possible include attributes plus the optional flag.
     */
    private Attributes attributes(String file, String url, String resource, String optional) {
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("file")).thenReturn(file);
        Mockito.when(attrs.getValue("url")).thenReturn(url);
        Mockito.when(attrs.getValue("resource")).thenReturn(resource);
        Mockito.when(attrs.getValue("optional")).thenReturn(optional);
        return attrs;
    }

    @Test
    public void begin_shouldCreateIncludeModelAndPushItOnStack() throws ActionException {
        Attributes attrs = attributes("myFile.xml", "http://example.com/config.xml", "myResource", "true");

        // pre‑condition: stack is empty
        assertTrue(ic.isModelStackEmpty());

        includeAction.begin(ic, "include", attrs);

        // after begin the stack must contain the IncludeModel
        assertFalse(ic.isModelStackEmpty());
        Model top = ic.peekModel();
        assertThat(top, instanceOf(IncludeModel.class));

        IncludeModel inc = (IncludeModel) top;
        assertEquals("myFile.xml", inc.getFile());
        assertEquals("http://example.com/config.xml", inc.getUrl());
        assertEquals("myResource", inc.getResource());
        assertEquals("true", inc.getOptional());

        // line number stored must be the one returned by Action.getLineNumber(...)
        int expectedLine = Action.getLineNumber(ic);
        assertEquals(expectedLine, inc.getLineNumber());

        // the IncludeAction must have remembered the model instance for later use
        assertSame(inc, getPrivateField(includeAction, "includeModel"));
    }

    @Test
    public void begin_withoutOptionalAttribute_storesNullOptional() throws ActionException {
        Attributes attrs = attributes(null, null, null, null);
        includeAction.begin(ic, "include", attrs);
        IncludeModel inc = (IncludeModel) ic.peekModel();
        assertNull(inc.getOptional());
        assertNull(inc.getFile());
        assertNull(inc.getUrl());
        assertNull(inc.getResource());
    }

    @Test
    public void end_withParent_shouldAddToParentAndPop() throws ActionException {
        // push a parent model onto the stack before invoking begin
        Model parent = new Model();
        parent.setTag("parent");
        ic.pushModel(parent);
        assertEquals(parent, ic.peekModel());

        Attributes attrs = attributes("parentFile.xml", null, null, null);
        includeAction.begin(ic, "include", attrs);

        // now the stack looks like [parent, includeModel]
        assertEquals(2, ic.getCopyOfModelStack().size());

        // invoke end – the includeModel should be attached to the parent and popped
        includeAction.end(ic, "include");

        // stack must be back to a single element (the parent)
        assertEquals(1, ic.getCopyOfModelStack().size());
        assertEquals(parent, ic.peekModel());

        // parent must contain the include model as a sub‑model
        List<Model> subs = parent.getSubModels();
        assertThat(subs, hasSize(1));
        assertThat(subs.get(0), instanceOf(IncludeModel.class));
        IncludeModel inc = (IncludeModel) subs.get(0);
        assertEquals("parentFile.xml", inc.getFile());
    }

    @Test
    public void end_withoutParent_shouldLeaveIncludeModelOnStack() throws ActionException {
        // no parent model on the stack
        assertTrue(ic.isModelStackEmpty());

        Attributes attrs = attributes("orphan.xml", null, null, null);
        includeAction.begin(ic, "include", attrs);
        IncludeModel inc = (IncludeModel) ic.peekModel();

        // invoke end – because there is no parent, the method must *not* pop
        includeAction.end(ic, "include");

        // the stack must still contain the include model
        assertFalse(ic.isModelStackEmpty());
        assertEquals(1, ic.getCopyOfModelStack().size());
        assertSame(inc, ic.peekModel());

        // the include model must not have any parent (its sub‑model list is empty)
        assertTrue(inc.getSubModels().isEmpty());
    }

    @Test
    public void end_whenInErrorFlagIsTrue_shouldDoNothing() throws ActionException {
        // push a dummy parent so that the stack would normally be altered
        Model parent = new Model();
        ic.pushModel(parent);
        Attributes attrs = attributes("error.xml", null, null, null);
        includeAction.begin(ic, "include", attrs);
        IncludeModel inc = (IncludeModel) ic.peekModel();

        // simulate an error condition
        setPrivateField(includeAction, "inError", true);

        // call end – nothing should happen
        includeAction.end(ic, "include");

        // stack must remain unchanged (parent + includeModel)
        Stack<Model> stackCopy = ic.getCopyOfModelStack();
        assertThat(stackCopy, hasSize(2));
        assertEquals(parent, stackCopy.get(0));
        assertEquals(inc, stackCopy.get(1));
    }

    // -------------------------------------------------------------------------
    // Utility reflection helpers (tests are in the same package, but the fields
    // are private)
    // -------------------------------------------------------------------------
    private Object getPrivateField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void setPrivateField(Object target, String fieldName, Object value) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
