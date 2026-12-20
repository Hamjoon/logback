package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.model.Model;


import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link TimestampAction}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constants defined in the class.</li>
 *   <li>Protected method {@code validPreconditions(...)} – normal and edge cases.</li>
 *   <li>Protected method {@code buildCurrentModel(...)} – correct population of a {@link TimestampModel}.</li>
 * </ul>
 *
 * Because {@code validPreconditions} and {@code buildCurrentModel} are protected,
 * a small concrete subclass {@link TestableTimestampAction} is used to expose them
 * as public methods for testing.
 */
public class TimestampActionTest {

    private TestableTimestampAction action;

    @Before
    public void setUp() {
        action = new TestableTimestampAction();
    }

    /** --------------------------------------------------------------------
     *  List of public members (constants) of TimestampAction
     *  ----------------------------------------------------------------- */
    @Test
    public void testPublicConstants() {
        assertEquals("datePattern", TimestampAction.DATE_PATTERN_ATTRIBUTE);
        assertEquals("timeReference", TimestampAction.TIME_REFERENCE_ATTRIBUTE);
    }

    /** --------------------------------------------------------------------
     *  validPreconditions – happy path (both required attributes present and non‑empty)
     *  ----------------------------------------------------------------- */
    @Test
    public void testValidPreconditions_AllAttributesPresent() throws Exception {
        Attributes attrs = createAttributes(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        // name and interpretationContext are not used in the method body,
        // so we can safely pass null.
        boolean result = action.publicValidPreconditions(null, "timestamp", attrs);
        assertTrue("Preconditions should be satisfied when required attributes are present", result);
    }

    /** --------------------------------------------------------------------
     *  validPreconditions – missing KEY_ATTRIBUTE
     *  ----------------------------------------------------------------- */
    @Test
    public void testValidPreconditions_MissingKey() throws Exception {
        Attributes attrs = createAttributes(
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        boolean result = action.publicValidPreconditions(null, "timestamp", attrs);
        assertFalse("Preconditions must fail when the key attribute is missing", result);
    }

    /** --------------------------------------------------------------------
     *  validPreconditions – missing DATE_PATTERN_ATTRIBUTE
     *  ----------------------------------------------------------------- */
    @Test
    public void testValidPreconditions_MissingDatePattern() throws Exception {
        Attributes attrs = createAttributes(
                Action.KEY_ATTRIBUTE, "myKey"
        );

        boolean result = action.publicValidPreconditions(null, "timestamp", attrs);
        assertFalse("Preconditions must fail when the datePattern attribute is missing", result);
    }

    /** --------------------------------------------------------------------
     *  validPreconditions – empty strings (including all‑space strings) for required attrs
     *  ----------------------------------------------------------------- */
    @Test
    public void testValidPreconditions_EmptyOrBlankValues() throws Exception {
        // Both attributes present but blank
        Attributes attrsBlank = createAttributes(
                Action.KEY_ATTRIBUTE, "   ",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, ""
        );

        boolean resultBlank = action.publicValidPreconditions(null, "timestamp", attrsBlank);
        assertFalse("Preconditions must fail when attributes are blank/empty", resultBlank);

        // Only key blank
        Attributes attrsKeyBlank = createAttributes(
                Action.KEY_ATTRIBUTE, "",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy"
        );

        boolean resultKeyBlank = action.publicValidPreconditions(null, "timestamp", attrsKeyBlank);
        assertFalse("Preconditions must fail when key attribute is blank", resultKeyBlank);

        // Only datePattern blank
        Attributes attrsPatternBlank = createAttributes(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "   "
        );

        boolean resultPatternBlank = action.publicValidPreconditions(null, "timestamp", attrsPatternBlank);
        assertFalse("Preconditions must fail when datePattern attribute is blank", resultPatternBlank);
    }

    /** --------------------------------------------------------------------
     *  buildCurrentModel – all attributes supplied (including optional ones)
     *  ----------------------------------------------------------------- */
    @Test
    public void testBuildCurrentModel_AllAttributes() throws Exception {
        Attributes attrs = createAttributes(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd HH:mm:ss",
                TimestampAction.TIME_REFERENCE_ATTRIBUTE, "1234567890",
                Action.SCOPE_ATTRIBUTE, "context"
        );

        TimestampModel model = (TimestampModel) action.publicBuildCurrentModel(null, "timestamp", attrs);

        assertEquals("myKey", model.getKey());
        assertEquals("yyyy-MM-dd HH:mm:ss", model.getDatePattern());
        assertEquals("1234567890", model.getTimeReference());
        assertEquals("context", model.getScopeStr());
    }

    /** --------------------------------------------------------------------
     *  buildCurrentModel – only required attributes (optional ones omitted)
     *  ----------------------------------------------------------------- */
    @Test
    public void testBuildCurrentModel_OnlyRequiredAttributes() throws Exception {
        Attributes attrs = createAttributes(
                Action.KEY_ATTRIBUTE, "onlyKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy/MM/dd"
        );

        TimestampModel model = (TimestampModel) action.publicBuildCurrentModel(null, "timestamp", attrs);

        assertEquals("onlyKey", model.getKey());
        assertEquals("yyyy/MM/dd", model.getDatePattern());
        // Optional attributes should be null when not supplied
        assertNull("timeReference should be null when not provided", model.getTimeReference());
        assertNull("scopeStr should be null when not provided", model.getScopeStr());
    }

    /** --------------------------------------------------------------------
     *  Helper method to build an AttributesImpl from an even‑length var‑args list.
     *  ----------------------------------------------------------------- */
    private Attributes createAttributes(Object... nameValuePairs) {
        AttributesImpl impl = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = (String) nameValuePairs[i];
            String value = (String) nameValuePairs[i + 1];
            impl.addAttribute("", "", name, "CDATA", value);
        }
        return impl;
    }

    /**
     * Small concrete subclass that makes the protected methods of {@link TimestampAction}
     * accessible for testing.
     */
    private static class TestableTimestampAction extends TimestampAction {
        public boolean publicValidPreconditions(
                SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }

        public TimestampModel publicBuildCurrentModel(
                SaxEventInterpretationContext ic, String name, Attributes attrs) {
            Model m = super.buildCurrentModel(ic, name, attrs);
            // The method contract guarantees the returned Model is a TimestampModel
            return (TimestampModel) m;
        }
    }
}
