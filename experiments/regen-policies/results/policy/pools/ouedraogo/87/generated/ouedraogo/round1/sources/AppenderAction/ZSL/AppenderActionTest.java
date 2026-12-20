package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;
import org.xml.sax.Attributes;

/**
 * JUnit 4 test suite for {@link AppenderAction}.
 *
 * The tests focus on the two protected methods that
 * {@code AppenderAction} overrides:
 *
 * <ul>
 *   <li>{@link #validPreconditions(SaxEventInterpretationContext, String, Attributes)}</li>
 *   <li>{@link #buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}</li>
 * </ul>
 *
 * Because {@code BaseModelAction} (the superclass) contains the public
 * {@code begin(...)} entry point that internally calls the two overridden
 * methods, we also verify that {@code begin} behaves as expected when the
 * pre‑conditions are satisfied or not.
 *
 * No mocking frameworks are used – only real objects that can be instantiated
 * with the public constructors listed in the supplied API.  A tiny concrete
 * implementation of {@link Attributes} is provided inside the test class to
 * supply attribute values.
 */
public class AppenderActionTest {

    private AppenderAction action;
    private SaxEventInterpretationContext ic;

    @Before
    public void setUp() {
        // The constructor of SaxEventInterpretationContext requires a Context and
        // a SaxEventInterpreter.  For the purpose of these unit tests the
        // context and interpreter are not needed, therefore we pass {@code null}.
        ic = new SaxEventInterpretationContext(null, null);
        action = new AppenderAction();
    }

    /**
     * Simple {@link Attributes} implementation that stores attribute name/value
     * pairs in a {@link Map}.  Only the {@code getValue(String)} method is needed
     * for the tests, the remaining methods return default values.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        void set(String name, String value) {
            map.put(name, value);
        }

        @Override
        public int getLength() {
            return map.size();
        }

        @Override
        public String getURI(int index) {
            return "";
        }

        @Override
        public String getLocalName(int index) {
            return "";
        }

        @Override
        public String getQName(int index) {
            return "";
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            // Not used in the production code; return null to satisfy the contract.
            return null;
        }

        @Override
        public String getType(String qName) {
            return "CDATA";
        }

        @Override
        public String getValue(String qName) {
            return map.get(qName);
        }
    }

    /**
     * Helper that invokes the protected {@code validPreconditions} method via
     * reflection.  This is necessary because the method is not public.
     */
    private boolean invokeValidPreconditions(String elementName, Attributes attrs) throws Exception {
        java.lang.reflect.Method m = AppenderAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ic, elementName, attrs);
    }

    /**
     * Helper that invokes the protected {@code buildCurrentModel} method via
     * reflection.
     */
    private Model invokeBuildCurrentModel(String elementName, Attributes attrs) throws Exception {
        java.lang.reflect.Method m = AppenderAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ic, elementName, attrs);
    }

    @Test
    public void testValidPreconditions_AllAttributesPresent() throws Exception {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.CLASS_ATTRIBUTE, "ch.qos.logback.core.ConsoleAppender");
        attrs.set(Action.NAME_ATTRIBUTE, "CONSOLE");

        boolean result = invokeValidPreconditions("appender", attrs);
        assertTrue("validPreconditions should return true when both class and name are present", result);
    }

    @Test
    public void testValidPreconditions_MissingClassAttribute() throws Exception {
        SimpleAttributes attrs = new SimpleAttributes();
        // deliberately omit CLASS_ATTRIBUTE
        attrs.set(Action.NAME_ATTRIBUTE, "CONSOLE");

        boolean result = invokeValidPreconditions("appender", attrs);
        assertFalse("validPreconditions should return false when class attribute is missing", result);
    }

    @Test
    public void testValidPreconditions_MissingNameAttribute() throws Exception {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.CLASS_ATTRIBUTE, "ch.qos.logback.core.ConsoleAppender");
        // deliberately omit NAME_ATTRIBUTE

        boolean result = invokeValidPreconditions("appender", attrs);
        assertFalse("validPreconditions should return false when name attribute is missing", result);
    }

    @Test
    public void testBuildCurrentModel_PopulatesAppenderModel() throws Exception {
        SimpleAttributes attrs = new SimpleAttributes();
        String expectedClass = "ch.qos.logback.core.ConsoleAppender";
        String expectedName = "CONSOLE";
        attrs.set(Action.CLASS_ATTRIBUTE, expectedClass);
        attrs.set(Action.NAME_ATTRIBUTE, expectedName);

        Model model = invokeBuildCurrentModel("appender", attrs);
        assertTrue("Returned model should be an instance of AppenderModel", model instanceof AppenderModel);
        AppenderModel appenderModel = (AppenderModel) model;

        // The AppenderModel class provides setters for className and name (used in the
        // production code).  The corresponding getters are not part of the supplied
        // API, therefore we retrieve the values via reflection.
        String actualClass = (String) invokeGetter(appenderModel, "getClassName");
        String actualName = (String) invokeGetter(appenderModel, "getName");

        assertEquals("Class name should be stored in the model", expectedClass, actualClass);
        assertEquals("Appender name should be stored in the model", expectedName, actualName);
    }

    /**
     * Utility that attempts to call a getter method (e.g. {@code getClassName})
     * via reflection.  If the method does not exist, it falls back to directly
     * accessing a field with the same name (minus the {@code get} prefix and
     * decapitalised).
     */
    private Object invokeGetter(Object target, String getterName) throws Exception {
        try {
            java.lang.reflect.Method getter = target.getClass().getMethod(getterName);
            return getter.invoke(target);
        } catch (NoSuchMethodException e) {
            // Fallback: look for a field with the expected name.
            String fieldName = Character.toLowerCase(getterName.charAt(3)) + getterName.substring(4);
            java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.get(target);
        }
    }

    /**
     * Integration‑style test that exercises the public {@code begin} method
     * of {@link BaseModelAction}.  When pre‑conditions are satisfied the
     * newly created {@link AppenderModel} must be on top of the interpretation
     * context's model stack.
     */
    @Test
    public void testBegin_PushesModelWhenPreconditionsValid() throws Exception {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(Action.CLASS_ATTRIBUTE, "ch.qos.logback.core.ConsoleAppender");
        attrs.set(Action.NAME_ATTRIBUTE, "CONSOLE");

        // The begin method may throw ActionException; we let JUnit surface any failures.
        action.begin(ic, "appender", attrs);

        assertFalse("Model stack should not be empty after a successful begin()", ic.isModelStackEmpty());
        Model top = ic.peekModel();
        assertTrue("Top of the model stack should be an AppenderModel", top instanceof AppenderModel);
        AppenderModel am = (AppenderModel) top;

        assertEquals("Class name stored in model must match the attribute",
                "ch.qos.logback.core.ConsoleAppender", invokeGetter(am, "getClassName"));
        assertEquals("Appender name stored in model must match the attribute",
                "CONSOLE", invokeGetter(am, "getName"));
    }

    /**
     * When the pre‑conditions are NOT satisfied, {@code begin} must NOT push a
     * model onto the stack.  The exact behaviour of {@code BaseModelAction}
     * (e.g. whether it logs an error) is not part of this test – we only verify
     * that the stack stays empty.
     */
    @Test
    public void testBegin_DoesNotPushModelWhenPreconditionsInvalid() throws Exception {
        SimpleAttributes attrs = new SimpleAttributes();
        // Missing required attributes
        attrs.set(Action.NAME_ATTRIBUTE, "MISSING_CLASS");

        action.begin(ic, "appender", attrs);

        assertTrue("Model stack must remain empty when preconditions fail", ic.isModelStackEmpty());
    }
}
