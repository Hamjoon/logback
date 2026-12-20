package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class TimestampActionTest {

    /** -----------------------------------------------------------------
     *  Helper subclass that makes the protected methods of TimestampAction
     *  publicly accessible for testing.
     *  ----------------------------------------------------------------- */
    private static class TestableTimestampAction extends TimestampAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               AttributesImpl attributes) {
            return super.validPreconditions(ctx, name, attributes);
        }

        public TimestampModel callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                                    String name,
                                                    AttributesImpl attributes) {
            return (TimestampModel) super.buildCurrentModel(ctx, name, attributes);
        }
    }

    /** -----------------------------------------------------------------
     *  1. List of public methods (inherited) from TimestampAction:
     *
     *  - void begin(SaxEventInterpretationContext saxEventInterpretationContext,
     *               String name,
     *               Attributes attributes) throws ActionException
     *
     *  - void body(SaxEventInterpretationContext ec,
     *               String body) throws ActionException
     *
     *  - void end(SaxEventInterpretationContext saxEventInterpretationContext,
     *             String name) throws ActionException
     *
     *  The class also overrides the following protected methods:
     *
     *  - boolean validPreconditions(SaxEventInterpretationContext interpretationContext,
     *                                String name,
     *                                Attributes attributes)
     *
     *  - Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
     *                            String name,
     *                            Attributes attributes)
     *  ----------------------------------------------------------------- */

    /** -----------------------------------------------------------------
     *  2. Basic test cases for the overridden methods.
     *  ----------------------------------------------------------------- */

    @Test
    public void testValidPreconditions_WithAllRequiredAttributes_ReturnsTrue() {
        TestableTimestampAction action = new TestableTimestampAction();

        // create a minimal SaxEventInterpretationContext (context & interpreter are not used)
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.KEY_ATTRIBUTE, "CDATA", "myKey");
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "yyyy-MM-dd");

        boolean result = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertTrue("validPreconditions should return true when required attributes are present", result);
    }

    @Test
    public void testValidPreconditions_MissingKey_ReturnsFalse() {
        TestableTimestampAction action = new TestableTimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        AttributesImpl attrs = new AttributesImpl();
        // key attribute omitted
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "yyyy-MM-dd");

        boolean result = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when key attribute is missing", result);
    }

    @Test
    public void testValidPreconditions_MissingDatePattern_ReturnsFalse() {
        TestableTimestampAction action = new TestableTimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.KEY_ATTRIBUTE, "CDATA", "myKey");
        // datePattern attribute omitted

        boolean result = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when datePattern attribute is missing", result);
    }

    @Test
    public void testValidPreconditions_EmptyKeyAndDatePattern_ReturnsFalse() {
        TestableTimestampAction action = new TestableTimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.KEY_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "");

        boolean result = action.callValidPreconditions(ctx, "timestamp", attrs);
        assertFalse("validPreconditions should return false when key and datePattern are empty", result);
    }

    /** -----------------------------------------------------------------
     *  3. Edge‑case tests for buildCurrentModel.
     *  ----------------------------------------------------------------- */

    @Test
    public void testBuildCurrentModel_AllAttributesSet() {
        TestableTimestampAction action = new TestableTimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.KEY_ATTRIBUTE, "CDATA", "myKey");
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "yyyy-MM-dd HH:mm:ss");
        attrs.addAttribute("", "", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "CDATA", "contextBirth");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "context");

        TimestampModel model = action.callBuildCurrentModel(ctx, "timestamp", attrs);

        assertNotNull("Model should not be null", model);
        assertEquals("myKey", model.getKey());
        assertEquals("yyyy-MM-dd HH:mm:ss", model.getDatePattern());
        assertEquals("contextBirth", model.getTimeReference());
        assertEquals("context", model.getScopeStr());
    }

    @Test
    public void testBuildCurrentModel_OptionalAttributesMissing() {
        TestableTimestampAction action = new TestableTimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.KEY_ATTRIBUTE, "CDATA", "onlyKey");
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "HH:mm");

        // No TIME_REFERENCE_ATTRIBUTE or SCOPE_ATTRIBUTE
        TimestampModel model = action.callBuildCurrentModel(ctx, "timestamp", attrs);

        assertNotNull("Model should not be null", model);
        assertEquals("onlyKey", model.getKey());
        assertEquals("HH:mm", model.getDatePattern());
        assertNull("timeReference should be null when not supplied", model.getTimeReference());
        assertNull("scopeStr should be null when not supplied", model.getScopeStr());
    }

    @Test
    public void testBuildCurrentModel_EmptyOptionalAttributes() {
        TestableTimestampAction action = new TestableTimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.KEY_ATTRIBUTE, "CDATA", "k");
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "yyyy");
        attrs.addAttribute("", "", TimestampAction.TIME_REFERENCE_ATTRIBUTE, "CDATA", "");
        attrs.addAttribute("", "", Action.SCOPE_ATTRIBUTE, "CDATA", "");

        TimestampModel model = action.callBuildCurrentModel(ctx, "timestamp", attrs);

        assertNotNull("Model should not be null", model);
        assertEquals("k", model.getKey());
        assertEquals("yyyy", model.getDatePattern());
        // Empty strings are kept as empty (not converted to null) by the action
        assertEquals("", model.getTimeReference());
        assertEquals("", model.getScopeStr());
    }

    /** -----------------------------------------------------------------
     *  4. Verify that the public lifecycle methods (begin, body, end) delegate
     *     without throwing when the pre‑conditions are satisfied.
     *
     *     The BaseModelAction implementation of these methods ultimately calls
     *     the overridden protected methods. We therefore invoke them with a
     *     well‑formed attribute set and assert that no exception is thrown.
     *  ----------------------------------------------------------------- */

    @Test
    public void testBegin_WithValidAttributes_DoesNotThrow() throws Exception {
        TimestampAction action = new TimestampAction();

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.KEY_ATTRIBUTE, "CDATA", "myKey");
        attrs.addAttribute("", "", TimestampAction.DATE_PATTERN_ATTRIBUTE, "CDATA", "yyyy-MM-dd");

        // The begin method may throw ActionException; we assert that it does not.
        action.begin(ctx, "timestamp", attrs);
        // No assertion needed – test passes if no exception propagates.
    }

    @Test
    public void testBody_DoesNotThrow() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        // Body text is irrelevant for TimestampAction; we just ensure no exception.
        action.body(ctx, "some body");
    }

    @Test
    public void testEnd_DoesNotThrow() throws Exception {
        TimestampAction action = new TimestampAction();
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        action.end(ctx, "timestamp");
    }
}
