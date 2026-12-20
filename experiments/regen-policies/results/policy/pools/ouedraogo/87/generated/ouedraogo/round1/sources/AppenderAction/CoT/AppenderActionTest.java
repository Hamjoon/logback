package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AppenderActionTest {

    /**
     * Minimal {@link Attributes} implementation that lets us supply arbitrary
     * attribute name/value pairs for the tests.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        SimpleAttributes put(String qName, String value) {
            map.put(qName, value);
            return this;
        }

        @Override public int getLength() { return map.size(); }
        @Override public String getURI(int index) { return ""; }
        @Override public String getLocalName(int index) { return ""; }
        @Override public String getQName(int index) {
            int i = 0;
            for (String q : map.keySet()) {
                if (i == index) return q;
                i++;
            }
            return null;
        }
        @Override public String getType(int index) { return "CDATA"; }
        @Override public String getValue(int index) {
            int i = 0;
            for (String v : map.values()) {
                if (i == index) return v;
                i++;
            }
            return null;
        }
        @Override public String getType(String qName) { return "CDATA"; }
        @Override public String getValue(String qName) { return map.get(qName); }
        @Override public int getIndex(String qName) {
            int i = 0;
            for (String key : map.keySet()) {
                if (key.equals(qName)) return i;
                i++;
            }
            return -1;
        }
        @Override public int getIndex(String uri, String localName) { return -1; }
    }

    /**
     * Helper to create a {@link SaxEventInterpretationContext} that does not rely
     * on any real Logback {@link ch.qos.logback.core.Context} implementation.
     * Both constructor arguments are allowed to be {@code null} for the purpose
     * of these unit tests because the methods we invoke do not touch them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Exposes the protected {@code buildCurrentModel} method via reflection.
     */
    private Model invokeBuildCurrentModel(AppenderAction action,
                                          SaxEventInterpretationContext ic,
                                          String elementName,
                                          Attributes attributes) throws Exception {
        java.lang.reflect.Method m = AppenderAction.class
                .getDeclaredMethod("buildCurrentModel",
                                   SaxEventInterpretationContext.class,
                                   String.class,
                                   Attributes.class);
        m.setAccessible(true);
        return (Model) m.invoke(action, ic, elementName, attributes);
    }

    /**
     * Exposes the protected {@code validPreconditions} method via reflection.
     */
    private boolean invokeValidPreconditions(AppenderAction action,
                                              SaxEventInterpretationContext ic,
                                              String elementName,
                                              Attributes attributes) throws Exception {
        java.lang.reflect.Method m = AppenderAction.class
                .getDeclaredMethod("validPreconditions",
                                   SaxEventInterpretationContext.class,
                                   String.class,
                                   Attributes.class);
        m.setAccessible(true);
        return (boolean) m.invoke(action, ic, elementName, attributes);
    }

    @Test
    public void testBuildCurrentModelCreatesAppenderModel() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        SimpleAttributes attrs = new SimpleAttributes()
                .put(AppenderAction.CLASS_ATTRIBUTE, "com.example.MyAppender")
                .put(AppenderAction.NAME_ATTRIBUTE, "myAppender");

        Model model = invokeBuildCurrentModel(action, ic, "appender", attrs);

        assertNotNull("Model should not be null", model);
        assertThat("Model should be an instance of AppenderModel",
                model, instanceOf(AppenderModel.class));

        // The concrete AppenderModel (via NamedComponentModel) provides
        // getClassName() and getName() – we use reflection to avoid compile‑time
        // dependency on those methods.
        java.lang.reflect.Method getClassName = model.getClass()
                .getMethod("getClassName");
        java.lang.reflect.Method getName = model.getClass()
                .getMethod("getName");

        String className = (String) getClassName.invoke(model);
        String name = (String) getName.invoke(model);

        assertEquals("com.example.MyAppender", className);
        assertEquals("myAppender", name);
    }

    @Test
    public void testValidPreconditionsAllAttributesPresent() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        SimpleAttributes attrs = new SimpleAttributes()
                .put(AppenderAction.CLASS_ATTRIBUTE, "com.example.MyAppender")
                .put(AppenderAction.NAME_ATTRIBUTE, "myAppender");

        boolean ok = invokeValidPreconditions(action, ic, "appender", attrs);
        assertTrue("Preconditions should be satisfied when both class and name are present", ok);
    }

    @Test
    public void testValidPreconditionsMissingClassAttribute() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        SimpleAttributes attrs = new SimpleAttributes()
                // class attribute omitted intentionally
                .put(AppenderAction.NAME_ATTRIBUTE, "myAppender");

        boolean ok = invokeValidPreconditions(action, ic, "appender", attrs);
        assertFalse("Preconditions should fail when class attribute is missing", ok);
    }

    @Test
    public void testValidPreconditionsMissingNameAttribute() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        SimpleAttributes attrs = new SimpleAttributes()
                .put(AppenderAction.CLASS_ATTRIBUTE, "com.example.MyAppender");
                // name attribute omitted intentionally

        boolean ok = invokeValidPreconditions(action, ic, "appender", attrs);
        assertFalse("Preconditions should fail when name attribute is missing", ok);
    }

    @Test
    public void testBeginThrowsActionExceptionWhenPreconditionsFail() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        SimpleAttributes attrs = new SimpleAttributes()
                // both required attributes missing
                ;

        try {
            action.begin(ic, "appender", attrs);
            fail("Expected ActionException because preconditions are not satisfied");
        } catch (ActionException e) {
            // Expected path – the message should contain the element name.
            assertThat(e.getMessage(), containsString("appender"));
        }
    }

    @Test
    public void testEndDoesNotThrowWhenModelStackIsEmpty() throws Exception {
        AppenderAction action = new AppenderAction();
        SaxEventInterpretationContext ic = createInterpretationContext();

        // Ensure the model stack is empty before calling end().
        assertTrue("Model stack should be empty before end()", ic.isModelStackEmpty());

        // end() should complete silently – no exception is expected.
        action.end(ic, "appender");
        // No assertion needed; the test passes if no exception propagates.
    }
}
