package ch.qos.logback.core.joran.action;

import static org.junit.Assert.*;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;

/**
 * Unit tests for {@link TimestampAction}.
 *
 * The tests focus on the two protected methods that contain the
 * actual business logic:
 *
 * <ul>
 *   <li>{@code validPreconditions}</li>
 *   <li>{@code buildCurrentModel}</li>
 * </ul>
 *
 * A small concrete subclass {@code TestableTimestampAction} is used to expose
 * these methods as {@code public} wrappers, allowing direct invocation from
 * the test code without needing to go through the full {@code begin} life‑cycle.
 *
 * Real {@link org.xml.sax.Attributes} objects are created with
 * {@link AttributesImpl}; no mocking of Logback classes is performed,
 * complying with the requirement to construct real objects.
 */
public class TimestampActionTest {

    /**
     * Subclass that makes the protected methods of {@link TimestampAction}
     * accessible for testing.
     */
    private static class TestableTimestampAction extends TimestampAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               AttributesImpl attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           AttributesImpl attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    // -----------------------------------------------------------------
    // Helper method to create an AttributesImpl instance with the given
    // name/value pairs.  The XML namespace URI and local name are left empty
    // because they are not used by TimestampAction.
    // -----------------------------------------------------------------
    private AttributesImpl attrs(String... nameValuePairs) {
        AttributesImpl a = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            a.addAttribute("", "", name, "CDATA", value);
        }
        return a;
    }

    // -----------------------------------------------------------------
    // validPreconditions tests
    // -----------------------------------------------------------------

    @Test
    public void validPreconditions_AllAttributesPresent_ReturnsTrue() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attributes = attrs(
                Action.KEY_ATTRIBUTE,      "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd",
                TimestampAction.TIME_REFERENCE_ATTRIBUTE, "now",
                Action.SCOPE_ATTRIBUTE,    "context"
        );

        boolean result = action.callValidPreconditions(null, "timestamp", attributes);
        assertTrue("Preconditions should be satisfied when all required attributes are present", result);
    }

    @Test
    public void validPreconditions_MissingKeyAttribute_ReturnsFalse() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attributes = attrs(
                // KEY_ATTRIBUTE omitted
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        boolean result = action.callValidPreconditions(null, "timestamp", attributes);
        assertFalse("Preconditions must fail when the key attribute is missing", result);
    }

    @Test
    public void validPreconditions_EmptyKeyAttribute_ReturnsFalse() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attributes = attrs(
                Action.KEY_ATTRIBUTE,      "",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        boolean result = action.callValidPreconditions(null, "timestamp", attributes);
        assertFalse("Preconditions must fail when the key attribute is empty", result);
    }

    @Test
    public void validPreconditions_KeyAllSpaces_ReturnsFalse() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attributes = attrs(
                Action.KEY_ATTRIBUTE,      "   ",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        boolean result = action.callValidPreconditions(null, "timestamp", attributes);
        assertFalse("Preconditions must fail when the key attribute contains only spaces", result);
    }

    @Test
    public void validPreconditions_MissingDatePattern_ReturnsFalse() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attributes = attrs(
                Action.KEY_ATTRIBUTE, "myKey"
                // DATE_PATTERN_ATTRIBUTE omitted
        );

        boolean result = action.callValidPreconditions(null, "timestamp", attributes);
        assertFalse("Preconditions must fail when the datePattern attribute is missing", result);
    }

    @Test
    public void validPreconditions_EmptyDatePattern_ReturnsFalse() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attributes = attrs(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, ""
        );

        boolean result = action.callValidPreconditions(null, "timestamp", attributes);
        assertFalse("Preconditions must fail when the datePattern attribute is empty", result);
    }

    @Test
    public void validPreconditions_BothRequiredAttributesMissing_ReturnsFalse() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attributes = attrs(
                // No KEY_ATTRIBUTE, no DATE_PATTERN_ATTRIBUTE
                TimestampAction.TIME_REFERENCE_ATTRIBUTE, "now"
        );

        boolean result = action.callValidPreconditions(null, "timestamp", attributes);
        assertFalse("Preconditions must fail when both required attributes are missing", result);
    }

    // -----------------------------------------------------------------
    // buildCurrentModel tests
    // -----------------------------------------------------------------

    @Test
    public void buildCurrentModel_AllAttributesSet_ModelPopulatedCorrectly() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attributes = attrs(
                Action.KEY_ATTRIBUTE,      "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy/MM/dd HH:mm:ss",
                TimestampAction.TIME_REFERENCE_ATTRIBUTE, "now",
                Action.SCOPE_ATTRIBUTE,    "context"
        );

        Model model = action.callBuildCurrentModel(null, "timestamp", attributes);
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of TimestampModel", model instanceof TimestampModel);

        TimestampModel tsModel = (TimestampModel) model;
        assertEquals("myKey", tsModel.getKey());
        assertEquals("yyyy/MM/dd HH:mm:ss", tsModel.getDatePattern());
        assertEquals("now", tsModel.getTimeReference());
        assertEquals("context", tsModel.getScopeStr());
    }

    @Test
    public void buildCurrentModel_OptionalAttributesMissing_NullValuesSet() {
        TestableTimestampAction action = new TestableTimestampAction();

        // Only the two required attributes are supplied; optional ones are omitted.
        AttributesImpl attributes = attrs(
                Action.KEY_ATTRIBUTE,      "onlyKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy"
                // TIME_REFERENCE_ATTRIBUTE and SCOPE_ATTRIBUTE are not set
        );

        Model model = action.callBuildCurrentModel(null, "timestamp", attributes);
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of TimestampModel", model instanceof TimestampModel);

        TimestampModel tsModel = (TimestampModel) model;
        assertEquals("onlyKey", tsModel.getKey());
        assertEquals("yyyy", tsModel.getDatePattern());
        assertNull("Time reference should be null when not supplied", tsModel.getTimeReference());
        assertNull("Scope string should be null when not supplied", tsModel.getScopeStr());
    }

    @Test
    public void buildCurrentModel_EmptyOptionalAttributes_EmptyStringsPreserved() {
        TestableTimestampAction action = new TestableTimestampAction();

        AttributesImpl attributes = attrs(
                Action.KEY_ATTRIBUTE,      "k",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "d",
                TimestampAction.TIME_REFERENCE_ATTRIBUTE, "",
                Action.SCOPE_ATTRIBUTE,    "   "   // three spaces
        );

        Model model = action.callBuildCurrentModel(null, "timestamp", attributes);
        assertNotNull(model);
        TimestampModel tsModel = (TimestampModel) model;

        assertEquals("k", tsModel.getKey());
        assertEquals("d", tsModel.getDatePattern());
        assertEquals("", tsModel.getTimeReference());
        // The scope string is taken verbatim; no trimming is performed by the action.
        assertEquals("   ", tsModel.getScopeStr());
    }
}
