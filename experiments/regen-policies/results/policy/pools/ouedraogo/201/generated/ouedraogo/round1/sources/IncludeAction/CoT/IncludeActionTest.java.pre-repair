package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ResourceModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link IncludeAction}.
 *
 * <p>This test class covers:
 * <ul>
 *   <li>All public methods inherited from {@link ResourceAction} ({@code begin} and {@code end}).</li>
 *   <li>The protected {@code makeNewResourceModel()} method that {@code IncludeAction} overrides.</li>
 *   <li>Edge‑case and exception scenarios such as null arguments and repeated calls.</li>
 * </ul>
 * </p>
 *
 * <p>Only the APIs listed in the problem statement are used; no additional third‑party
 * mocking frameworks are employed.</p>
 */
public class IncludeActionTest {

    /**
     * Helper that creates a minimal, usable {@link SaxEventInterpretationContext}.
     *
     * <p>The real Logback class has a public no‑arg constructor, so reflection is not
     * required. If the constructor ever changes, the test will fail, which is
     * appropriate because the test suite is meant to validate the public contract
     * of {@code IncludeAction} against the supplied library version.</p>
     *
     * @return a new {@link SaxEventInterpretationContext} instance
     */
    private SaxEventInterpretationContext createContext() {
        return new SaxEventInterpretationContext();
    }

    /**
     * Helper that creates an {@link Attributes} instance containing a single
     * {@code file} attribute. The attribute name matches the constant
     * {@code Action.FILE_ATTRIBUTE} defined in the parent class.
     *
     * @return an {@link Attributes} object with a dummy file attribute
     */
    private Attributes createAttributesWithFile(String fileName) {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.FILE_ATTRIBUTE, "CDATA", fileName);
        return attrs;
    }

    // -----------------------------------------------------------------------
    //  Tests for the protected makeNewResourceModel() method
    // -----------------------------------------------------------------------

    @Test
    public void testMakeNewResourceModelReturnsIncludeModel() throws Exception {
        IncludeAction action = new IncludeAction();

        // Invoke the protected method via reflection
        ResourceModel model = (ResourceModel) IncludeAction.class
                .getDeclaredMethod("makeNewResourceModel")
                .invoke(action);

        assertNotNull("makeNewResourceModel() must not return null", model);
        assertTrue("Returned model should be an instance of IncludeModel",
                model instanceof IncludeModel);
    }

    @Test
    public void testMakeNewResourceModelCreatesNewInstanceEachCall() throws Exception {
        IncludeAction action = new IncludeAction();

        ResourceModel first = (ResourceModel) IncludeAction.class
                .getDeclaredMethod("makeNewResourceModel")
                .invoke(action);
        ResourceModel second = (ResourceModel) IncludeAction.class
                .getDeclaredMethod("makeNewResourceModel")
                .invoke(action);

        assertNotSame("Each call must return a distinct object", first, second);
    }

    @Test
    public void testMakeNewResourceModelIsSubclassOfResourceModel() throws Exception {
        IncludeAction action = new IncludeAction();

        ResourceModel model = (ResourceModel) IncludeAction.class
                .getDeclaredMethod("makeNewResourceModel")
                .invoke(action);

        assertTrue("IncludeModel must extend ResourceModel",
                ResourceModel.class.isAssignableFrom(model.getClass()));
    }

    // -----------------------------------------------------------------------
    //  Tests for the public begin(...) method inherited from ResourceAction
    // -----------------------------------------------------------------------

    @Test
    public void testBeginWithValidArgumentsDoesNotThrow() throws Exception {
        IncludeAction action = new IncludeAction();
        SaxEventInterpretationContext ctx = createContext();
        Attributes attrs = createAttributesWithFile("test.xml");

        // The begin method declares ActionException, so we let the test fail
        // if any exception is thrown.
        action.begin(ctx, "include", attrs);
    }

    @Test(expected = ActionException.class)
    public void testBeginWithNullContextThrowsActionException() throws Exception {
        IncludeAction action = new IncludeAction();
        Attributes attrs = createAttributesWithFile("test.xml");

        // Passing a null interpretation context should cause an ActionException
        // according to the contract of Action.begin(...).
        action.begin(null, "include", attrs);
    }

    @Test(expected = ActionException.class)
    public void testBeginWithNullAttributesThrowsActionException() throws Exception {
        IncludeAction action = new IncludeAction();
        SaxEventInterpretationContext ctx = createContext();

        // Null attributes are illegal; the implementation in ResourceAction
        // validates the argument and throws ActionException.
        action.begin(ctx, "include", null);
    }

    // -----------------------------------------------------------------------
    //  Tests for the public end(...) method inherited from ResourceAction
    // -----------------------------------------------------------------------

    @Test
    public void testEndWithValidArgumentsDoesNotThrow() throws Exception {
        IncludeAction action = new IncludeAction();
        SaxEventInterpretationContext ctx = createContext();

        // Typically a well‑formed configuration will call begin() first;
        // however, end() should be safe to call on its own.
        action.end(ctx, "include");
    }

    @Test(expected = ActionException.class)
    public void testEndWithNullContextThrowsActionException() throws Exception {
        IncludeAction action = new IncludeAction();

        // Null interpretation context must result in an ActionException.
        action.end(null, "include");
    }

    @Test(expected = ActionException.class)
    public void testEndWithNullNameThrowsActionException() throws Exception {
        IncludeAction action = new IncludeAction();
        SaxEventInterpretationContext ctx = createContext();

        // A null element name is illegal and should trigger an ActionException.
        action.end(ctx, null);
    }
}
