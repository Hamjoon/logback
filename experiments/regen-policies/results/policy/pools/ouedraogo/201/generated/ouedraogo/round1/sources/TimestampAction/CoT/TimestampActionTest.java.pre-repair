package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class TimestampActionTest {

    /** Helper to build an Attributes instance from a map of name‑>value. */
    private Attributes createAttributes(Map<String, String> map) {
        AttributesImpl attrs = new AttributesImpl();
        for (Map.Entry<String, String> e : map.entrySet()) {
            // (uri, localName, qName, type, value)
            attrs.addAttribute("", "", e.getKey(), "CDATA", e.getValue());
        }
        return attrs;
    }

    /** Obtains the protected validPreconditions method via reflection. */
    private boolean invokeValidPreconditions(TimestampAction action,
                                              SaxEventInterpretationContext ctx,
                                              String elementName,
                                              Attributes attrs) throws Exception {
        Method m = TimestampAction.class.getDeclaredMethod(
                "validPreconditions",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (Boolean) m.invoke(action, ctx, elementName, attrs);
    }

    /** Obtains the protected buildCurrentModel method via reflection. */
    private TimestampModel invokeBuildCurrentModel(TimestampAction action,
                                                   SaxEventInterpretationContext ctx,
                                                   String elementName,
                                                   Attributes attrs) throws Exception {
        Method m = TimestampAction.class.getDeclaredMethod(
                "buildCurrentModel",
                SaxEventInterpretationContext.class,
                String.class,
                Attributes.class);
        m.setAccessible(true);
        return (TimestampModel) m.invoke(action, ctx, elementName, attrs);
    }

    /** --------------------------------------------------------------------- *
     *  BASIC VALIDATION TESTS – validPreconditions
     *  --------------------------------------------------------------------- */

    @Test
    public void validPreconditionsReturnsTrueWhenAllRequiredAttributesPresent()
            throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        Map<String, String> map = new HashMap<>();
        map.put(Action.KEY_ATTRIBUTE, "myKey");
        map.put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");
        Attributes attrs = createAttributes(map);

        assertTrue(invokeValidPreconditions(action, ctx, "timestamp", attrs));
    }

    @Test
    public void validPreconditionsFailsWhenKeyIsMissing() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        Map<String, String> map = new HashMap<>();
        // key omitted
        map.put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");
        Attributes attrs = createAttributes(map);

        assertFalse(invokeValidPreconditions(action, ctx, "timestamp", attrs));
    }

    @Test
    public void validPreconditionsFailsWhenKeyIsEmptyString() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        Map<String, String> map = new HashMap<>();
        map.put(Action.KEY_ATTRIBUTE, "");
        map.put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");
        Attributes attrs = createAttributes(map);

        assertFalse(invokeValidPreconditions(action, ctx, "timestamp", attrs));
    }

    @Test
    public void validPreconditionsFailsWhenKeyIsAllSpaces() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        Map<String, String> map = new HashMap<>();
        map.put(Action.KEY_ATTRIBUTE, "   \t");
        map.put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd");
        Attributes attrs = createAttributes(map);

        assertFalse(invokeValidPreconditions(action, ctx, "timestamp", attrs));
    }

    @Test
    public void validPreconditionsFailsWhenDatePatternIsMissing() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        Map<String, String> map = new HashMap<>();
        map.put(Action.KEY_ATTRIBUTE, "myKey");
        // datePattern omitted
        Attributes attrs = createAttributes(map);

        assertFalse(invokeValidPreconditions(action, ctx, "timestamp", attrs));
    }

    @Test
    public void validPreconditionsFailsWhenDatePatternIsEmpty() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        Map<String, String> map = new HashMap<>();
        map.put(Action.KEY_ATTRIBUTE, "myKey");
        map.put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "");
        Attributes attrs = createAttributes(map);

        assertFalse(invokeValidPreconditions(action, ctx, "timestamp", attrs));
    }

    @Test
    public void validPreconditionsFailsWhenDatePatternIsAllSpaces() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        Map<String, String> map = new HashMap<>();
        map.put(Action.KEY_ATTRIBUTE, "myKey");
        map.put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "   ");
        Attributes attrs = createAttributes(map);

        assertFalse(invokeValidPreconditions(action, ctx, "timestamp", attrs));
    }

    /** --------------------------------------------------------------------- *
     *  MODEL BUILDING TESTS – buildCurrentModel
     *  --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModelPopulatesAllFieldsWhenAllAttributesProvided()
            throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        Map<String, String> map = new HashMap<>();
        map.put(Action.KEY_ATTRIBUTE, "myKey");
        map.put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy/MM/dd HH:mm:ss");
        map.put(TimestampAction.TIME_REFERENCE_ATTRIBUTE, "contextBirth");
        map.put(Action.SCOPE_ATTRIBUTE, "local");
        Attributes attrs = createAttributes(map);

        TimestampModel model = invokeBuildCurrentModel(action, ctx, "timestamp", attrs);

        assertNotNull(model);
        assertEquals("myKey", model.getKey());
        assertEquals("yyyy/MM/dd HH:mm:ss", model.getDatePattern());
        assertEquals("contextBirth", model.getTimeReference());
        assertEquals("local", model.getScopeStr());
    }

    @Test
    public void buildCurrentModelHandlesMissingOptionalAttributesGracefully()
            throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        // Only the two mandatory attributes are supplied.
        Map<String, String> map = new HashMap<>();
        map.put(Action.KEY_ATTRIBUTE, "keyOnly");
        map.put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "dd-MM-yyyy");
        Attributes attrs = createAttributes(map);

        TimestampModel model = invokeBuildCurrentModel(action, ctx, "timestamp", attrs);

        assertNotNull(model);
        assertEquals("keyOnly", model.getKey());
        assertEquals("dd-MM-yyyy", model.getDatePattern());
        // Optional attributes should be null when not present.
        assertNull(model.getTimeReference());
        assertNull(model.getScopeStr());
    }

    /** --------------------------------------------------------------------- *
     *  EDGE CASES FOR buildCurrentModel
     *  --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModelAcceptsEmptyStringForOptionalAttributes()
            throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        Map<String, String> map = new HashMap<>();
        map.put(Action.KEY_ATTRIBUTE, "k");
        map.put(TimestampAction.DATE_PATTERN_ATTRIBUTE, "MM/dd/yyyy");
        map.put(TimestampAction.TIME_REFERENCE_ATTRIBUTE, ""); // empty string
        map.put(Action.SCOPE_ATTRIBUTE, "   ");               // spaces only
        Attributes attrs = createAttributes(map);

        TimestampModel model = invokeBuildCurrentModel(action, ctx, "timestamp", attrs);

        assertNotNull(model);
        assertEquals("k", model.getKey());
        assertEquals("MM/dd/yyyy", model.getDatePattern());
        // The action does not trim; the raw value is stored.
        assertEquals("", model.getTimeReference());
        assertEquals("   ", model.getScopeStr());
    }

    /** --------------------------------------------------------------------- *
     *  VALIDATION OF OptionHelper Interaction (indirect)
     *  --------------------------------------------------------------------- *
     *
     *  The TimestampAction uses OptionHelper.isNullOrEmptyOrAllSpaces
     *  to validate the mandatory attributes.  The following tests
     *  verify that the method behaves correctly for a few representative
     *  inputs.  They do not mock OptionHelper – they call the real static
     *  method which is part of the allowed API.
     */

    @Test
    public void optionHelperDetectsNullOrEmptyOrAllSpacesCorrectly() {
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("\t\n"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("a"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces(" a "));
    }
}
