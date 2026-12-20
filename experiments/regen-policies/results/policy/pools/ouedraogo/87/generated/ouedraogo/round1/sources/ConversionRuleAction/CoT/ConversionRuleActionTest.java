package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ConversionRuleAction}.
 *
 * The class under test only overrides two protected methods:
 * <ul>
 *   <li>{@code validPreconditions(...)} – checks attribute presence and logs warnings/errors.</li>
 *   <li>{@code buildCurrentModel(...)} – creates a {@link ConversionRuleModel} from XML attributes.</li>
 * </ul>
 *
 * Because the methods are protected we expose them via a thin public subclass.
 * A very small {@link Attributes} implementation is provided to supply attribute
 * values without needing a full SAX parser.
 */
public class ConversionRuleActionTest {

    /**
     * Simple {@link Attributes} implementation that stores a map of attribute
     * name → value. All other methods return defaults because they are not used
     * by the code under test.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        void set(String qName, String value) {
            map.put(qName, value);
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
            return (String) map.keySet().toArray()[index];
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            return (String) map.values().toArray()[index];
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            int i = 0;
            for (String key : map.keySet()) {
                if (key.equals(qName)) {
                    return i;
                }
                i++;
            }
            return -1;
        }

        @Override
        public String getType(String uri, String localName) {
            return "CDATA";
        }

        @Override
        public String getType(String qName) {
            return "CDATA";
        }

        @Override
        public String getValue(String uri, String localName) {
            return null;
        }

        @Override
        public String getValue(String qName) {
            return map.get(qName);
        }
    }

    /**
     * Subclass that makes the protected methods of {@link ConversionRuleAction}
     * public for testing.
     */
    private static class TestableConversionRuleAction extends ConversionRuleAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                               String name,
                                               Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String name,
                                           Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * required by the methods under test. The constructor only stores the
     * supplied {@link Context} and {@link SaxEventInterpreter}; both can be
     * {@code null} for the purposes of these tests because the code under
     * test never dereferences them.
     */
    private static SaxEventInterpretationContext dummyContext() {
        return new SaxEventInterpretationContext(null, (SaxEventInterpreter) null);
    }

    /* --------------------------------------------------------------
     *  Tests for validPreconditions(...)
     * -------------------------------------------------------------- */

    @Test
    public void validPreconditions_missingBothClassAttributes_returnsFalse() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "myWord"); // conversionWord is required by validator but not used for result
        // no CLASS_ATTRIBUTE and no CONVERTER_CLASS_ATTRIBUTE

        TestableConversionRuleAction action = new TestableConversionRuleAction();
        boolean result = action.callValidPreconditions(dummyContext(), "conversionRule", attrs);
        assertFalse("Preconditions should be invalid when both class attributes are missing", result);
    }

    @Test
    public void validPreconditions_onlyClassAttributePresent_returnsTrue() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "myWord");
        attrs.set(Action.CLASS_ATTRIBUTE, "com.example.MyConverter"); // CLASS_ATTRIBUTE is defined in Action

        TestableConversionRuleAction action = new TestableConversionRuleAction();
        boolean result = action.callValidPreconditions(dummyContext(), "conversionRule", attrs);
        assertTrue("Preconditions should be valid when CLASS_ATTRIBUTE is present", result);
    }

    @Test
    public void validPreconditions_onlyConverterClassAttributePresent_returnsTrue() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "myWord");
        attrs.set(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.MyOldConverter");

        TestableConversionRuleAction action = new TestableConversionRuleAction();
        boolean result = action.callValidPreconditions(dummyContext(), "conversionRule", attrs);
        assertTrue("Preconditions should be valid when only deprecated CONVERTER_CLASS_ATTRIBUTE is present", result);
    }

    @Test
    public void validPreconditions_bothClassAttributesPresent_classOverrides_returnsTrue() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "myWord");
        attrs.set(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.Old");
        attrs.set(Action.CLASS_ATTRIBUTE, "com.example.New");

        TestableConversionRuleAction action = new TestableConversionRuleAction();
        boolean result = action.callValidPreconditions(dummyContext(), "conversionRule", attrs);
        assertTrue("Preconditions should be valid when both attributes are present (class overrides)", result);
    }

    @Test
    public void validPreconditions_emptyClassAttribute_treatedAsMissing_returnsFalse() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "myWord");
        attrs.set(Action.CLASS_ATTRIBUTE, ""); // empty string should be considered missing

        TestableConversionRuleAction action = new TestableConversionRuleAction();
        boolean result = action.callValidPreconditions(dummyContext(), "conversionRule", attrs);
        // Both attributes are effectively missing → invalid
        assertFalse("Empty CLASS_ATTRIBUTE should be treated as missing and cause invalid preconditions", result);
    }

    /* --------------------------------------------------------------
     *  Tests for buildCurrentModel(...)
     * -------------------------------------------------------------- */

    @Test
    public void buildCurrentModel_allAttributesSet_classOverridesConverterClass() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "wordX");
        attrs.set(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.OldConverter");
        attrs.set(Action.CLASS_ATTRIBUTE, "com.example.NewConverter");

        TestableConversionRuleAction action = new TestableConversionRuleAction();
        Model model = action.callBuildCurrentModel(dummyContext(), "conversionRule", attrs);
        assertTrue("Returned model should be a ConversionRuleModel", model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;

        assertEquals("Conversion word should be set from attribute", "wordX", crModel.getConversionWord());
        assertEquals("CLASS_ATTRIBUTE should override converterClass attribute", "com.example.NewConverter", crModel.getConverterClass());
    }

    @Test
    public void buildCurrentModel_onlyConverterClassAttribute_setsClassName() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "wordY");
        attrs.set(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.OnlyConverter");

        TestableConversionRuleAction action = new TestableConversionRuleAction();
        Model model = action.callBuildCurrentModel(dummyContext(), "conversionRule", attrs);
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;

        assertEquals("Conversion word should be set", "wordY", crModel.getConversionWord());
        assertEquals("Converter class should be set from deprecated attribute", "com.example.OnlyConverter", crModel.getConverterClass());
    }

    @Test
    public void buildCurrentModel_noClassAttributes_classNameRemainsNull() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "wordZ");
        // No CLASS_ATTRIBUTE nor CONVERTER_CLASS_ATTRIBUTE

        TestableConversionRuleAction action = new TestableConversionRuleAction();
        Model model = action.callBuildCurrentModel(dummyContext(), "conversionRule", attrs);
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;

        assertEquals("Conversion word should be set", "wordZ", crModel.getConversionWord());
        assertNull("Converter class should be null when no class attribute is supplied", crModel.getConverterClass());
    }

    @Test
    public void buildCurrentModel_emptyClassAttribute_isIgnored() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "wordEmpty");
        attrs.set(Action.CLASS_ATTRIBUTE, ""); // empty string – should be ignored
        attrs.set(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.Fallback");

        TestableConversionRuleAction action = new TestableConversionRuleAction();
        Model model = action.callBuildCurrentModel(dummyContext(), "conversionRule", attrs);
        assertTrue(model instanceof ConversionRuleModel);
        ConversionRuleModel crModel = (ConversionRuleModel) model;

        assertEquals("Conversion word should be set", "wordEmpty", crModel.getConversionWord());
        // empty CLASS_ATTRIBUTE should not override the converterClass value
        assertEquals("Empty CLASS_ATTRIBUTE should be ignored, fallback to converterClass", "com.example.Fallback", crModel.getConverterClass());
    }
}
