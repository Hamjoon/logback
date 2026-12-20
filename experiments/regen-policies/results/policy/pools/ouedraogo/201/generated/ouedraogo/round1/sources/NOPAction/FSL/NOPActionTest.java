package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.model.Model;


import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;

public class NOPActionTest {

    /**
     * Helper to create a fresh NOPAction and a fresh, empty interpretation context.
     */
    private static class Fixture {
        final NOPAction action = new NOPAction();
        // The constructor of SaxEventInterpretationContext allows null values for Context and SaxEventInterpreter.
        // NOPAction does not touch the context, therefore using null is safe for our tests.
        final SaxEventInterpretationContext ec = new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void beginDoesNothingWhenAttributesAreNull() throws ActionException {
        Fixture f = new Fixture();

        // Capture the state before the call
        Map<String, String> beforeProps = f.ec.getCopyOfPropertyMap();
        Stack<Model> beforeStack = f.ec.getCopyOfModelStack();

        // Call begin with null attributes
        f.action.begin(f.ec, "someElement", null);

        // Verify that nothing has changed
        assertEquals("Property map must stay unchanged after NOPAction.begin()", beforeProps,
                f.ec.getCopyOfPropertyMap());
        assertEquals("Model stack must stay unchanged after NOPAction.begin()", beforeStack,
                f.ec.getCopyOfModelStack());
    }

    @Test
    public void beginDoesNothingWithNonNullAttributes() throws ActionException {
        Fixture f = new Fixture();

        // Prepare a non‑empty Attributes instance
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr1", "attr1", "CDATA", "value1");
        attrs.addAttribute("", "attr2", "attr2", "CDATA", "value2");

        // Capture the state before the call
        Map<String, String> beforeProps = f.ec.getCopyOfPropertyMap();
        Stack<Model> beforeStack = f.ec.getCopyOfModelStack();

        // Call begin
        f.action.begin(f.ec, "testElement", attrs);

        // Verify that the context is still untouched
        assertEquals(beforeProps, f.ec.getCopyOfPropertyMap());
        assertEquals(beforeStack, f.ec.getCopyOfModelStack());
    }

    @Test
    public void endDoesNothing() throws ActionException {
        Fixture f = new Fixture();

        // Populate the context a little to be sure end does not clear it
        f.ec.addSubstitutionProperty("key", "value");
        Model dummyModel = new Model() {}; // anonymous concrete Model
        f.ec.pushModel(dummyModel);

        // Capture the state before end()
        Map<String, String> beforeProps = f.ec.getCopyOfPropertyMap();
        Stack<Model> beforeStack = f.ec.getCopyOfModelStack();

        // Call end
        f.action.end(f.ec, "someElement");

        // Verify that nothing has been removed or altered
        assertEquals("Properties must be unchanged after NOPAction.end()", beforeProps,
                f.ec.getCopyOfPropertyMap());
        assertEquals("Model stack must be unchanged after NOPAction.end()", beforeStack,
                f.ec.getCopyOfModelStack());
    }

    @Test
    public void multipleInvocationsLeaveContextUntouched() throws ActionException {
        Fixture f = new Fixture();

        // Initial state
        Map<String, String> initialProps = f.ec.getCopyOfPropertyMap();
        Stack<Model> initialStack = f.ec.getCopyOfModelStack();

        // Perform a sequence of begin / end calls
        for (int i = 0; i < 5; i++) {
            f.action.begin(f.ec, "elem" + i, null);
            f.action.end(f.ec, "elem" + i);
        }

        // Verify that the context is still exactly as it was before
        assertEquals(initialProps, f.ec.getCopyOfPropertyMap());
        assertEquals(initialStack, f.ec.getCopyOfModelStack());
    }

    @Test
    public void toStringReturnsNonNullAndContainsClassName() {
        NOPAction action = new NOPAction();
        String s = action.toString();
        assertNotNull("toString() must not return null", s);
        // The default implementation in Action inherits from Object and may include the class name.
        // At a minimum we expect the simple class name to appear.
        assertTrue("toString() should contain the class name",
                s.contains(NOPAction.class.getSimpleName()));
    }

    @Test
    public void beginAndEndAcceptNullInterpretationContext() throws ActionException {
        NOPAction action = new NOPAction();

        // According to the signature, a null context is allowed (it will just be ignored).
        // The test ensures that no NullPointerException is thrown.
        action.begin(null, "elem", null);
        action.end(null, "elem");
        // If we reach this point, the test passes.
    }
}
