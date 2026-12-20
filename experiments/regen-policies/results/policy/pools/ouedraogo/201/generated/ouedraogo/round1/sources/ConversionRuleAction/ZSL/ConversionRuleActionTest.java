package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConversionRuleActionTest {

    /**
     * Simple {@link Attributes} implementation that stores attribute values in a map.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        void add(String qName, String value) {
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
            int i = 0;
            for (String qName : map.keySet()) {
                if (i == index) {
                    return qName;
                }
                i++;
            }
            return null;
        }

        @Override
        public String getType(int index) {
            return "CDATA";
        }

        @Override
        public String getValue(int index) {
            return getValue(getQName(index));
        }

        @Override
        public int getIndex(String uri, String localName) {
            return -1;
        }

        @Override
        public int getIndex(String qName) {
            int i = 0;
            for (String name : map.keySet()) {
                if (name.equals(qName)) {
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
     * Helper subclass that makes the protected methods of {@link ConversionRuleAction}
     * accessible for testing.
     */
    private static class TestableConversionRuleAction extends ConversionRuleAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        Model callBuildCurrentModel(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /**
     * Creates a minimal {@link SaxEventInterpretationContext}. The {@code Context}
     * and {@code SaxEventInterpreter} parameters are not used by the code under test,
     * therefore {@code null} values are acceptable.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, (SaxEventInterpreter) null);
    }

    // -------------------------------------------------------------------------
    // validPreconditions tests
    // -------------------------------------------------------------------------

    @Test
    public void validPreconditions_returnsFalse_whenMissingBothClassAttributes() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.add(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "myWord");

        TestableConversionRuleAction action = new TestableConversionRuleAction();
        boolean result = action.callValidPreconditions(createInterpretationContext(), "conversionRule", attrs);

        assertFalse("Preconditions should be false when both CLASS_ATTRIBUTE and CONVERTER_CLASS_ATTRIBUTE are missing", result);
    }

    @Test
    public void validPreconditions_returnsTrue_whenOnlyClassAttributePresent() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.add(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "myWord");
        attrs.add(Action.CLASS_ATTRIBUTE, "com.example.MyConverter");

        TestableConversionRuleAction action = new TestableConversionRuleAction();
        boolean result = action.callValidPreconditions(createInterpretationContext(), "conversionRule", attrs);

        assertTrue("Preconditions should be true when CLASS_ATTRIBUTE is present", result);
    }

    @Test
    public void validPreconditions_returnsTrue_whenOnlyConverterClassAttributePresent() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.add(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "myWord");
        attrs.add(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.OldConverter");

        TestableConversionRuleAction action = new TestableConversionRuleAction();
        boolean result = action.callValidPreconditions(createInterpretationContext(), "conversionRule", attrs);

        assertTrue("Preconditions should be true when only the deprecated CONVERTER_CLASS_ATTRIBUTE is present", result);
    }

    @Test
    public void validPreconditions_returnsTrue_whenBothClassAttributesPresent() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.add(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "myWord");
        attrs.add(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.OldConverter");
        attrs.add(Action.CLASS_ATTRIBUTE, "com.example.NewConverter");

        TestableConversionRuleAction action = new TestableConversionRuleAction();
        boolean result = action.callValidPreconditions(createInterpretationContext(), "conversionRule", attrs);

        assertTrue("Preconditions should be true when both CLASS_ATTRIBUTE and CONVERTER_CLASS_ATTRIBUTE are present", result);
    }

    // -------------------------------------------------------------------------
    // buildCurrentModel tests
    // -------------------------------------------------------------------------

    @Test
    public void buildCurrentModel_setsConversionWord_andClassFromConverterClass_whenOnlyConverterClassGiven() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.add(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "word1");
        attrs.add(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.OldConverter");

        TestableConversionRuleAction action = new TestableConversionRuleAction();
        Model model = action.callBuildCurrentModel(createInterpretationContext(), "conversionRule", attrs);
        assertThat(model, instanceOf(ConversionRuleModel.class));

        ConversionRuleModel crm = (ConversionRuleModel) model;
        assertEquals("word1", crm.getConversionWord());
        // getConverterClass() returns the class name set via setClassName()
        assertEquals("com.example.OldConverter", crm.getConverterClass());
    }

    @Test
    public void buildCurrentModel_usesClassAttribute_overConverterClass_whenBothPresent() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.add(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "word2");
        attrs.add(ConversionRuleAction.CONVERTER_CLASS_ATTRIBUTE, "com.example.OldConverter");
        attrs.add(Action.CLASS_ATTRIBUTE, "com.example.NewConverter");

        TestableConversionRuleAction action = new TestableConversionRuleAction();
        Model model = action.callBuildCurrentModel(createInterpretationContext(), "conversionRule", attrs);
        assertThat(model, instanceOf(ConversionRuleModel.class));

        ConversionRuleModel crm = (ConversionRuleModel) model;
        assertEquals("word2", crm.getConversionWord());
        assertEquals("com.example.NewConverter", crm.getConverterClass());
    }

    @Test
    public void buildCurrentModel_setsOnlyConversionWord_whenNoClassAttributesProvided() {
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.add(JoranConstants.CONVERSION_WORD_ATTRIBUTE, "onlyWord");

        TestableConversionRuleAction action = new TestableConversionRuleAction();
        Model model = action.callBuildCurrentModel(createInterpretationContext(), "conversionRule", attrs);
        assertThat(model, instanceOf(ConversionRuleModel.class));

        ConversionRuleModel crm = (ConversionRuleModel) model;
        assertEquals("onlyWord", crm.getConversionWord());
        // When no class attribute is supplied, the converter class should be null
        assertNull("Converter class should be null when neither attribute is supplied", crm.getConverterClass());
    }
}
