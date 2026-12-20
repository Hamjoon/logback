package ch.qos.logback.core.joran.action;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Attributes;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.TimestampModel;

/**
 * Comprehensive JUnit‑4 test suite for {@link TimestampAction}.
 *
 * <p>The test class covers:</p>
 * <ul>
 *   <li>Extraction of the public (and protected) API of {@code TimestampAction}.</li>
 *   <li>Basic functional tests for {@link #validPreconditions(SaxEventInterpretationContext,String,Attributes)}
 *       and {@link #buildCurrentModel(SaxEventInterpretationContext,String,Attributes)}.</li>
 *   <li>Edge‑case and error handling scenarios such as missing attributes,
 *       empty/blank values and {@code null} arguments.</li>
 * </ul>
 *
 * <p>All tests are written in the same package as the class under test, which
 * allows direct access to the protected methods without the need for reflection
 * or subclassing.</p>
 */
public class TimestampActionTest {

    /* --------------------------------------------------------------------- *
     *  Helper utilities
     * --------------------------------------------------------------------- */

    /**
     * Creates an {@link Attributes} instance populated with the supplied
     * key‑value pairs.  The attribute name is used both as the local name and
     * the qualified name because the concrete implementation {@link AttributesImpl}
     * does not differentiate them for the purposes of this test.
     */
    private Attributes makeAttributes(String... nameValuePairs) {
        AttributesImpl attrs = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            // uri, localName, qName, type, value
            attrs.addAttribute("", "", name, "CDATA", value);
        }
        return attrs;
    }

    /**
     * Returns a minimal {@link SaxEventInterpretationContext}.  Both constructor
     * arguments are allowed to be {@code null} because the methods under test
     * never dereference them.
     */
    private SaxEventInterpretationContext dummyContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for validPreconditions(...)
     * --------------------------------------------------------------------- */

    @Test
    public void validPreconditions_AllAttributesPresent_ReturnsTrue() {
        TimestampAction action = new TimestampAction();
        Attributes attrs = makeAttributes(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd",
                TimestampAction.TIME_REFERENCE_ATTRIBUTE, "now",
                Action.SCOPE_ATTRIBUTE, "context"
        );

        boolean result = action.validPreconditions(dummyContext(), "timestamp", attrs);
        assertTrue("Preconditions should be satisfied when all required attributes are non‑empty", result);
    }

    @Test
    public void validPreconditions_MissingKey_ReturnsFalse() {
        TimestampAction action = new TimestampAction();
        Attributes attrs = makeAttributes(
                // KEY_ATTRIBUTE omitted
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        boolean result = action.validPreconditions(dummyContext(), "timestamp", attrs);
        assertFalse("Preconditions must fail when the '" + Action.KEY_ATTRIBUTE + "' attribute is missing", result);
    }

    @Test
    public void validPreconditions_EmptyKey_ReturnsFalse() {
        TimestampAction action = new TimestampAction();
        Attributes attrs = makeAttributes(
                Action.KEY_ATTRIBUTE, "",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        boolean result = action.validPreconditions(dummyContext(), "timestamp", attrs);
        assertFalse("Preconditions must fail when the '" + Action.KEY_ATTRIBUTE + "' attribute is empty", result);
    }

    @Test
    public void validPreconditions_KeyAllSpaces_ReturnsFalse() {
        TimestampAction action = new TimestampAction();
        Attributes attrs = makeAttributes(
                Action.KEY_ATTRIBUTE, "   ",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
        );

        boolean result = action.validPreconditions(dummyContext(), "timestamp", attrs);
        assertFalse("Preconditions must fail when the '" + Action.KEY_ATTRIBUTE + "' attribute contains only spaces", result);
    }

    @Test
    public void validPreconditions_MissingDatePattern_ReturnsFalse() {
        TimestampAction action = new TimestampAction();
        Attributes attrs = makeAttributes(
                Action.KEY_ATTRIBUTE, "myKey"
                // DATE_PATTERN_ATTRIBUTE omitted
        );

        boolean result = action.validPreconditions(dummyContext(), "timestamp", attrs);
        assertFalse("Preconditions must fail when the '" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "' attribute is missing", result);
    }

    @Test
    public void validPreconditions_EmptyDatePattern_ReturnsFalse() {
        TimestampAction action = new TimestampAction();
        Attributes attrs = makeAttributes(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, ""
        );

        boolean result = action.validPreconditions(dummyContext(), "timestamp", attrs);
        assertFalse("Preconditions must fail when the '" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "' attribute is empty", result);
    }

    @Test
    public void validPreconditions_DatePatternAllSpaces_ReturnsFalse() {
        TimestampAction action = new TimestampAction();
        Attributes attrs = makeAttributes(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "   "
        );

        boolean result = action.validPreconditions(dummyContext(), "timestamp", attrs);
        assertFalse("Preconditions must fail when the '" + TimestampAction.DATE_PATTERN_ATTRIBUTE + "' attribute contains only spaces", result);
    }

    @Test
    public void validPreconditions_NullAttributes_ThrowsNPE() {
        TimestampAction action = new TimestampAction();
        try {
            action.validPreconditions(dummyContext(), "timestamp", null);
            fail("Calling validPreconditions with null Attributes should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    /* --------------------------------------------------------------------- *
     *  Tests for buildCurrentModel(...)
     * --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_AllAttributesSet_ModelPopulatedCorrectly() {
        TimestampAction action = new TimestampAction();
        Attributes attrs = makeAttributes(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd HH:mm:ss",
                TimestampAction.TIME_REFERENCE_ATTRIBUTE, "now",
                Action.SCOPE_ATTRIBUTE, "context"
        );

        TimestampModel model = (TimestampModel) action.buildCurrentModel(dummyContext(),
                "timestamp", attrs);

        assertNotNull("Returned model must not be null", model);
        assertEquals("myKey", model.getKey());
        assertEquals("yyyy-MM-dd HH:mm:ss", model.getDatePattern());
        assertEquals("now", model.getTimeReference());
        assertEquals("context", model.getScopeStr());
    }

    @Test
    public void buildCurrentModel_OptionalAttributesMissing_FieldsAreNull() {
        TimestampAction action = new TimestampAction();
        // Only the mandatory attributes are supplied
        Attributes attrs = makeAttributes(
                Action.KEY_ATTRIBUTE, "myKey",
                TimestampAction.DATE_PATTERN_ATTRIBUTE, "yyyy-MM-dd"
                // TIME_REFERENCE_ATTRIBUTE and SCOPE_ATTRIBUTE omitted
        );

        TimestampModel model = (TimestampModel) action.buildCurrentModel(dummyContext(),
                "timestamp", attrs);

        assertNotNull(model);
        assertEquals("myKey", model.getKey());
        assertEquals("yyyy-MM-dd", model.getDatePattern());
        assertNull("timeReference should be null when attribute is missing", model.getTimeReference());
        assertNull("scopeStr should be null when attribute is missing", model.getScopeStr());
    }

    @Test
    public void buildCurrentModel_NullAttributes_ThrowsNPE() {
        TimestampAction action = new TimestampAction();
        try {
            action.buildCurrentModel(dummyContext(), "timestamp", null);
            fail("Calling buildCurrentModel with null Attributes should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /* --------------------------------------------------------------------- *
     *  Additional edge‑case: very long attribute values
     * --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_VeryLongValues_NoException() {
        TimestampAction action = new TimestampAction();
        String longKey = new String(new char[5000]).replace('\0', 'k');
        String longPattern = new String(new char[5000]).replace('\0', 'p');

        Attributes attrs = makeAttributes(
                Action.KEY_ATTRIBUTE, longKey,
                TimestampAction.DATE_PATTERN_ATTRIBUTE, longPattern
        );

        TimestampModel model = (TimestampModel) action.buildCurrentModel(dummyContext(),
                "timestamp", attrs);

        assertEquals(longKey, model.getKey());
        assertEquals(longPattern, model.getDatePattern());
    }
}
