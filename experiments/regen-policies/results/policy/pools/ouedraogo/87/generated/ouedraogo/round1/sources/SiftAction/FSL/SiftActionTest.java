package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SiftActionTest {

    /** Helper to create a minimal {@link SaxEventInterpretationContext}. */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Context and SaxEventInterpreter are external to the “this library” restrictions,
        // therefore they can be safely mocked with Mockito.
        ch.qos.logback.core.Context mockContext = Mockito.mock(ch.qos.logback.core.Context.class);
        ch.qos.logback.core.joran.spi.SaxEventInterpreter mockInterpreter =
                Mockito.mock(ch.qos.logback.core.joran.spi.SaxEventInterpreter.class);
        return new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /** Creates an {@link Attributes} mock that reports the given number of attributes. */
    private Attributes mockAttributes(int length) {
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(length);
        // For non‑zero length we provide dummy name/value pairs so that any code that
        // queries them does not encounter null pointer exceptions.
        if (length > 0) {
            for (int i = 0; i < length; i++) {
                Mockito.when(attrs.getLocalName(i)).thenReturn("attr" + i);
                Mockito.when(attrs.getValue(i)).thenReturn("value" + i);
            }
        }
        return attrs;
    }

    @Test
    public void testValidPreconditionsWithNoAttributes() {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        Attributes emptyAttrs = mockAttributes(0);

        // The validator inside SiftAction expects zero attributes → should be valid.
        assertTrue("Preconditions should be valid when there are no attributes",
                action.validPreconditions(ic, "sift", emptyAttrs));
    }

    @Test
    public void testValidPreconditionsWithAttributesFails() {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        Attributes attrs = mockAttributes(2); // any non‑zero number triggers failure

        assertFalse("Preconditions should be invalid when attributes are present",
                action.validPreconditions(ic, "sift", attrs));
    }

    @Test
    public void testBuildCurrentModelReturnsSiftModel() {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        Model model = action.buildCurrentModel(ic, "sift", mockAttributes(0));

        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertTrue("Model must be an instance of SiftModel", model instanceof SiftModel);
        // SiftModel extends Model, so a simple property check is enough.
        assertEquals("Tag should be null by default", null, model.getTag());
    }

    @Test
    public void testBeginPushesSiftModelOntoStackWhenPreconditionsPass() throws ActionException {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        Attributes emptyAttrs = mockAttributes(0);

        // Preconditions are satisfied → begin should push a SiftModel.
        action.begin(ic, "sift", emptyAttrs);

        assertFalse("Model stack must not be empty after a successful begin()", ic.isModelStackEmpty());
        Model top = ic.peekModel();
        assertNotNull("Top of the stack should be a model", top);
        assertTrue("Top of the stack must be a SiftModel", top instanceof SiftModel);
    }

    @Test(expected = ActionException.class)
    public void testBeginThrowsWhenPreconditionsFail() throws ActionException {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        Attributes attrs = mockAttributes(1); // non‑zero → invalid

        // The BaseModelAction implementation is expected to abort with an ActionException
        // when preconditions are not met.
        action.begin(ic, "sift", attrs);
    }

    @Test
    public void testEndDoesNotAlterStackWhenModelIsPresent() throws ActionException {
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ic = createInterpretationContext();
        Attributes emptyAttrs = mockAttributes(0);

        // Simulate a normal lifecycle: begin → end.
        action.begin(ic, "sift", emptyAttrs);
        Model beforeEnd = ic.peekModel();
        assertNotNull("Model must be on the stack before end()", beforeEnd);

        action.end(ic, "sift");

        // After end, the model stack should be empty because BaseModelAction.end()
        // normally pops the model that was pushed by begin().
        assertTrue("Model stack should be empty after end()", ic.isModelStackEmpty());
    }
}
