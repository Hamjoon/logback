/*****************************************************************************************
 * JUnit 4 test suite for {@link ch.qos.logback.core.joran.action.EventEvaluatorAction}
 *
 * The tests verify the behaviour of the two protected methods declared in
 * {@code EventEvaluatorAction} as well as the public {@code begin(...)} method
 * inherited from {@link ch.qos.logback.core.joran.action.BaseModelAction}.
 *
 * Because the methods under test are protected we expose them through a small
 * concrete subclass that simply forwards the calls.  All objects are created
 * using the public constructors that are part of the supplied API – no mocks
 * or external library classes are used.
 *
 * The test suite covers:
 *
 * 1. {@code validPreconditions(...)} – it must accept a configuration that
 *    provides a non‑empty {@code name} attribute.
 *
 * 2. {@code buildCurrentModel(...)} – it must create an {@link
 *    ch.qos.logback.core.model.EventEvaluatorModel} and correctly store the
 *    {@code class} and {@code name} attribute values.  The values are inspected
 *    via reflection because the getters are not part of the public API.
 *
 * 3. {@code begin(...)} – after a successful {@code begin} call the newly
 *    created model must be on top of the {@link
 *    ch.qos.logback.core.joran.spi.SaxEventInterpretationContext} model stack.
 *
 * The test deliberately avoids any use of mocking frameworks for library types
 * (e.g. {@code Context}) as required by the task description.
 *****************************************************************************************/

package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * Concrete subclass that makes the protected methods of {@link EventEvaluatorAction}
 * visible for the test code.
 */
class TestableEventEvaluatorAction extends EventEvaluatorAction {

    /** expose {@code validPreconditions(...)} */
    public boolean exposeValidPreconditions(SaxEventInterpretationContext ctx,
                                             String name,
                                             AttributesImpl attrs) {
        return super.validPreconditions(ctx, name, attrs);
    }

    /** expose {@code buildCurrentModel(...)} */
    public Model exposeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                         String name,
                                         AttributesImpl attrs) {
        return super.buildCurrentModel(ctx, name, attrs);
    }
}

/**
 * Minimal stub implementation of {@link ch.qos.logback.core.Context}.
 *
 * The real {@code Context} interface contains many methods, but for the purpose
 * of these tests we only need a concrete instance that can be passed to the
 * {@link SaxEventInterpretationContext} constructor.  All methods are implemented
 * as no‑ops or return {@code null}.
 */
class SimpleContext implements ch.qos.logback.core.Context {

    @Override public String getName() { return "simple-context"; }
    @Override public void setName(String name) { /* no‑op */ }
    @Override public ch.qos.logback.core.spi.StatusManager getStatusManager() { return null; }
    @Override public void addStatus(ch.qos.logback.core.status.Status status) { /* no‑op */ }
    @Override public void addInfo(String msg) { /* no‑op */ }
    @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
    @Override public void addWarn(String msg) { /* no‑op */ }
    @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
    @Override public void addError(String msg) { /* no‑op */ }
    @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
    @Override public void setContext(ch.qos.logback.core.spi.ContextAware declaredOrigin) { /* no‑op */ }
    @Override public ch.qos.logback.core.spi.ContextAware getDeclaredOrigin() { return null; }
    @Override public void reset() { /* no‑op */ }
}

/**
 * The actual test class.
 */
public class EventEvaluatorActionTest {

    /** Helper that creates a fully populated {@link AttributesImpl} instance
     *  containing the required {@code class} and {@code name} attributes. */
    private AttributesImpl createAttributes(String className, String name) {
        AttributesImpl attrs = new AttributesImpl();
        // The constants are defined in the superclass {@code Action}
        attrs.addAttribute("", "", Action.CLASS_ATTRIBUTE, "CDATA", className);
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE,  "CDATA", name);
        return attrs;
    }

    @Test
    public void testValidPreconditionsAcceptsNonEmptyName() throws Exception {
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();

        // a very small interpretation context – the context and interpreter can be null
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new SimpleContext(), null);

        AttributesImpl attrs = createAttributes("my.pkg.MyEvaluator", "myEvaluator");

        // The method is expected to return true because the name attribute is present
        boolean result = action.exposeValidPreconditions(ctx, "eventEvaluator", attrs);
        assertTrue("validPreconditions should succeed when a non‑empty name attribute is supplied", result);
    }

    @Test
    public void testBuildCurrentModelCreatesCorrectModelAndSetsAttributes() throws Exception {
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new SimpleContext(), null);
        String expectedClass = "my.pkg.MyEvaluator";
        String expectedName  = "myEvaluator";

        AttributesImpl attrs = createAttributes(expectedClass, expectedName);

        Model model = action.exposeBuildCurrentModel(ctx, "eventEvaluator", attrs);
        assertNotNull("Model returned by buildCurrentModel must not be null", model);
        assertTrue("Model must be an instance of EventEvaluatorModel", model instanceof EventEvaluatorModel);
        EventEvaluatorModel eem = (EventEvaluatorModel) model;

        // The public API does not expose getters for class/name, therefore we use reflection
        // to verify that the fields have been set correctly.
        // ---- className field (declared in NamedComponentModel) ----
        Field classNameField = null;
        Class<?> clazz = eem.getClass();
        while (clazz != null && classNameField == null) {
            try {
                classNameField = clazz.getDeclaredField("className");
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        assertNotNull("Unable to locate 'className' field via reflection", classNameField);
        classNameField.setAccessible(true);
        Object classNameValue = classNameField.get(eem);
        assertEquals("className field must contain the supplied value", expectedClass, classNameValue);

        // ---- name field (also declared in NamedComponentModel) ----
        Field nameField = null;
        clazz = eem.getClass();
        while (clazz != null && nameField == null) {
            try {
                nameField = clazz.getDeclaredField("name");
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        assertNotNull("Unable to locate 'name' field via reflection", nameField);
        nameField.setAccessible(true);
        Object nameValue = nameField.get(eem);
        assertEquals("name field must contain the supplied value", expectedName, nameValue);
    }

    @Test
    public void testBeginPushesModelOntoContextStack() throws Exception {
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(new SimpleContext(), null);
        AttributesImpl attrs = createAttributes("my.pkg.MyEvaluator", "myEvaluator");

        // invoke the public begin method – this should perform the pre‑condition check,
        // create the model and push it onto the context's model stack.
        try {
            action.begin(ctx, "eventEvaluator", attrs);
        } catch (ActionException e) {
            fail("begin() threw an unexpected ActionException: " + e.getMessage());
        }

        // After a successful begin the model stack must contain exactly one element
        // and that element must be an EventEvaluatorModel.
        Stack<Model> stackCopy = ctx.getCopyOfModelStack();
        assertEquals("Model stack should contain exactly one element after begin()", 1, stackCopy.size());

        Model top = stackCopy.peek();
        assertTrue("Top of the model stack must be an EventEvaluatorModel", top instanceof EventEvaluatorModel);
    }
}
