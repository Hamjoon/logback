package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link EventEvaluatorAction}.
 *
 * <p>The tests focus on the two protected methods that {@code EventEvaluatorAction}
 * overrides from {@link BaseModelAction}:</p>
 *
 * <ul>
 *   <li>{@code buildCurrentModel(...)} – creates an {@link EventEvaluatorModel}
 *       and populates its {@code className} and {@code name} attributes.</li>
 *   <li>{@code validPreconditions(...)} – delegates to {@code PreconditionValidator}.
 *       Because {@code PreconditionValidator} is not part of the supplied source set,
 *       we only verify that the method can be invoked without throwing unexpected
 *       exceptions and that it returns a boolean.</li>
 * </ul>
 *
 * <p>Both methods are {@code protected}; therefore the tests reach them via
 * reflection.  The test class builds concrete {@link AttributesImpl} instances
 * (a standard SAX implementation) and a minimal {@link SaxEventInterpretationContext}
 * using a dummy {@link Context} and a stub {@link SaxEventInterpreter} (the
 * interpreter is never used by the methods under test).</p>
 */
public class EventEvaluatorActionTest {

    // -----------------------------------------------------------------------
    // Helper utilities
    // -----------------------------------------------------------------------

    /**
     * Returns the {@code Method} object for a protected method of
     * {@link EventEvaluatorAction} and makes it accessible.
     */
    private Method getAccessibleMethod(String methodName, Class<?>... parameterTypes) throws Exception {
        Method m = EventEvaluatorAction.class.getDeclaredMethod(methodName, parameterTypes);
        m.setAccessible(true);
        return m;
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}.  The
     * {@link SaxEventInterpreter} argument is not used by the methods we test,
     * so a simple anonymous stub is sufficient.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        Context dummyContext = new ContextBase(); // ContextBase is a concrete implementation of Context
        SaxEventInterpreter dummyInterpreter = new SaxEventInterpreter() {
            // No behaviour needed for the current tests
        };
        return new SaxEventInterpretationContext(dummyContext, dummyInterpreter);
    }

    // -----------------------------------------------------------------------
    // Tests for buildCurrentModel(...)
    // -----------------------------------------------------------------------

    @Test
    public void testBuildCurrentModelCreatesEventEvaluatorModel() throws Exception {
        EventEvaluatorAction action = new EventEvaluatorAction();
        Method buildMethod = getAccessibleMethod("buildCurrentModel",
                SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", EventEvaluatorAction.CLASS_ATTRIBUTE, "CDATA", "com.example.MyEvaluator");
        attrs.addAttribute("", "", EventEvaluatorAction.NAME_ATTRIBUTE, "CDATA", "myEvaluator");

        Model result = (Model) buildMethod.invoke(action,
                createInterpretationContext(), "eventEvaluator", attrs);

        assertNotNull("The returned model must not be null", result);
        assertTrue("The returned model must be an instance of EventEvaluatorModel",
                result instanceof EventEvaluatorModel);
    }

    @Test
    public void testBuildCurrentModelSetsClassNameAndName() throws Exception {
        EventEvaluatorAction action = new EventEvaluatorAction();
        Method buildMethod = getAccessibleMethod("buildCurrentModel",
                SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class);

        final String expectedClass = "com.example.CustomEvaluator";
        final String expectedName = "customEval";

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", EventEvaluatorAction.CLASS_ATTRIBUTE, "CDATA", expectedClass);
        attrs.addAttribute("", "", EventEvaluatorAction.NAME_ATTRIBUTE, "CDATA", expectedName);

        EventEvaluatorModel model = (EventEvaluatorModel) buildMethod.invoke(action,
                createInterpretationContext(), "eventEvaluator", attrs);

        // The EventEvaluatorModel inherits the setters from NamedComponentModel.
        // Those setters store the values in the underlying map – we can retrieve them
        // via the public getters defined in NamedComponentModel (not shown here).
        // Since the getters are not part of the supplied API, we verify the values
        // indirectly by checking the string representation that includes both fields.
        // The toString implementation of Model includes the name and class name.
        String modelString = model.toString();
        assertTrue("Model string must contain the expected class name",
                modelString.contains(expectedClass));
        assertTrue("Model string must contain the expected component name",
                modelString.contains(expectedName));
    }

    @Test
    public void testBuildCurrentModelHandlesMissingAttributes() throws Exception {
        EventEvaluatorAction action = new EventEvaluatorAction();
        Method buildMethod = getAccessibleMethod("buildCurrentModel",
                SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class);

        // No attributes are supplied at all.
        AttributesImpl emptyAttrs = new AttributesImpl();

        EventEvaluatorModel model = (EventEvaluatorModel) buildMethod.invoke(action,
                createInterpretationContext(), "eventEvaluator", emptyAttrs);

        // When an attribute is missing, the underlying call to Attributes.getValue()
        // returns null. The model should therefore hold null for those fields.
        // As with the previous test, we rely on toString not containing the words
        // "null" for className or name (the default string does not print nulls).
        String modelString = model.toString();
        assertFalse("Model string should not contain the literal word 'null'",
                modelString.toLowerCase().contains("null"));
    }

    @Test(expected = NullPointerException.class)
    public void testBuildCurrentModelWithNullInterpretationContext() throws Exception {
        EventEvaluatorAction action = new EventEvaluatorAction();
        Method buildMethod = getAccessibleMethod("buildCurrentModel",
                SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", EventEvaluatorAction.CLASS_ATTRIBUTE, "CDATA", "anyClass");
        attrs.addAttribute("", "", EventEvaluatorAction.NAME_ATTRIBUTE, "CDATA", "anyName");

        // Passing null for the interpretation context must result in NPE
        buildMethod.invoke(action, null, "eventEvaluator", attrs);
    }

    // -----------------------------------------------------------------------
    // Tests for validPreconditions(...)
    // -----------------------------------------------------------------------

    @Test
    public void testValidPreconditionsExecutesWithoutException() throws Exception {
        EventEvaluatorAction action = new EventEvaluatorAction();
        Method precondMethod = getAccessibleMethod("validPreconditions",
                SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", EventEvaluatorAction.NAME_ATTRIBUTE, "CDATA", "someName");

        // The actual boolean result depends on PreconditionValidator (which we cannot
        // instantiate here).  The important contract is that the method does not
        // throw an unexpected exception and returns a boolean.
        Object result = precondMethod.invoke(action,
                createInterpretationContext(), "eventEvaluator", attrs);

        assertTrue("Result must be a Boolean", result instanceof Boolean);
    }

    @Test
    public void testValidPreconditionsWithMissingNameAttribute() throws Exception {
        EventEvaluatorAction action = new EventEvaluatorAction();
        Method precondMethod = getAccessibleMethod("validPreconditions",
                SaxEventInterpretationContext.class, String.class, org.xml.sax.Attributes.class);

        // No NAME_ATTRIBUTE supplied – PreconditionValidator should mark it invalid.
        AttributesImpl attrs = new AttributesImpl();

        Object result = precondMethod.invoke(action,
                createInterpretationContext(), "eventEvaluator", attrs);

        assertTrue("Result must be a Boolean", result instanceof Boolean);
        // We cannot assert the exact value (true/false) without the validator's code,
        // but we can assert that a boolean is returned.
    }

    // -----------------------------------------------------------------------
    // Minimal concrete Context implementation required by SaxEventInterpretationContext
    // -----------------------------------------------------------------------

    /**
     * A very small {@link Context} implementation needed only for constructing a
     * {@link SaxEventInterpretationContext}.  All methods are no‑ops because the
     * tests never query the context.
     */
    private static class ContextBase implements Context {
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) { }
        @Override public void start() { }
        @Override public void stop() { }
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void addLifeCycleListener(ch.qos.logback.core.spi.LifeCycleListener listener) { }
        @Override public void removeLifeCycleListener(ch.qos.logback.core.spi.LifeCycleListener listener) { }
        @Override public void reset() { }
        @Override public java.util.List<Status> getStatusManager() { return null; }
        @Override public ch.qos.logback.core.spi.ContextAware getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public void register(Class<?> clazz) { }
        @Override public void deregister(Class<?> clazz) { }
        @Override public void putObjectIfAbsent(String key, Object value) { }
    }
}
