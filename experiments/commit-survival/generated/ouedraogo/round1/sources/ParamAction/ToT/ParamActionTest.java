package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.ParamModel;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ParamActionTest {

    private ParamAction paramAction;
    private SaxEventInterpretationContext ic;
    private static final String ELEMENT_NAME = "param";

    @Before
    public void setUp() {
        // a concrete Context implementation from Logback core
        ContextBase context = new ContextBase();

        // ParamAction extends ContextAwareBase, therefore we must set a context
        paramAction = new ParamAction();
        paramAction.setContext(context);

        // SaxEventInterpretationContext needs a Context and a SaxEventInterpreter.
        // For the purpose of these unit tests the interpreter is not used,
        // therefore we can safely pass null.
        ic = new SaxEventInterpretationContext(context, null);
    }

    /**
     * Helper to invoke the protected {@code validPreconditions} method.
     */
    private boolean invokeValidPreconditions(Attributes attributes) throws Exception {
        Method m = ParamAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(paramAction, ic, ELEMENT_NAME, attributes);
    }

    /**
     * Helper to invoke the protected {@code buildCurrentModel} method.
     */
    private ParamModel invokeBuildCurrentModel(Attributes attributes) throws Exception {
        Method m = ParamAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        Object result = m.invoke(paramAction, ic, ELEMENT_NAME, attributes);
        assertTrue("Result must be a ParamModel", result instanceof ParamModel);
        return (ParamModel) result;
    }

    @Test
    public void testValidPreconditionsWithAllAttributes() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        // name attribute
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myParam");
        // value attribute
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "myValue");

        boolean ok = invokeValidPreconditions(attrs);
        assertTrue("Preconditions should be satisfied when both name and value are present", ok);
    }

    @Test
    public void testValidPreconditionsMissingName() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        // only value attribute
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "myValue");

        boolean ok = invokeValidPreconditions(attrs);
        assertFalse("Preconditions must fail when name attribute is missing", ok);
    }

    @Test
    public void testValidPreconditionsMissingValue() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        // only name attribute
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "myParam");

        boolean ok = invokeValidPreconditions(attrs);
        assertFalse("Preconditions must fail when value attribute is missing", ok);
    }

    @Test
    public void testValidPreconditionsEmptyAttributes() throws Exception {
        AttributesImpl attrs = new AttributesImpl(); // no attributes at all
        boolean ok = invokeValidPreconditions(attrs);
        assertFalse("Preconditions must fail when both attributes are missing", ok);
    }

    @Test
    public void testBuildCurrentModelSetsNameAndValue() throws Exception {
        final String expectedName = "logFile";
        final String expectedValue = "/var/log/app.log";

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", expectedName);
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", expectedValue);

        ParamModel model = invokeBuildCurrentModel(attrs);
        assertEquals("ParamModel name should be set from attribute", expectedName, model.getName());
        assertEquals("ParamModel value should be set from attribute", expectedValue, model.getValue());
    }

    @Test
    public void testBuildCurrentModelWithEmptyStrings() throws Exception {
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.NAME_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "");

        ParamModel model = invokeBuildCurrentModel(attrs);
        assertEquals("Empty name attribute should result in empty name", "", model.getName());
        assertEquals("Empty value attribute should result in empty value", "", model.getValue());
    }

    @Test
    public void testBuildCurrentModelWhenAttributesMissing() throws Exception {
        // No name attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.VALUE_ATTRIBUTE, "CDATA", "someValue");

        ParamModel model = invokeBuildCurrentModel(attrs);
        // According to the implementation, missing attributes result in null values
        assertNull("Missing name attribute should lead to null name", model.getName());
        assertEquals("Value attribute should be set correctly", "someValue", model.getValue());
    }
}
