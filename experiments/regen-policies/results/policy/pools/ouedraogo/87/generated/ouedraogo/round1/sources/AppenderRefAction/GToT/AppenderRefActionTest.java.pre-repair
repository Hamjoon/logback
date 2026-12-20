package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AppenderRefActionTest {

    // -----------------------------------------------------------------
    // Helper to create a minimal SaxEventInterpretationContext.
    // The constructor accepts a Context and a SaxEventInterpreter.
    // For the purpose of these tests we can safely pass null for both
    // because the methods under test do not dereference them.
    // -----------------------------------------------------------------
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    // -----------------------------------------------------------------
    // 1. BASIC TESTS
    // -----------------------------------------------------------------

    @Test
    public void buildCurrentModel_createsAppenderRefModel_andSetsRef() throws Exception {
        // Arrange
        AppenderRefAction action = new AppenderRefAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "myAppender");

        // Act
        Model model = action.buildCurrentModel(createInterpretationContext(), "appender-ref", attrs);

        // Assert
        assertThat(model, instanceOf(AppenderRefModel.class));
        AppenderRefModel arm = (AppenderRefModel) model;
        assertEquals("myAppender", arm.getRef());
    }

    @Test
    public void buildCurrentModel_whenRefMissing_refIsNull() throws Exception {
        // Arrange
        AppenderRefAction action = new AppenderRefAction();
        AttributesImpl attrs = new AttributesImpl(); // no attributes added

        // Act
        Model model = action.buildCurrentModel(createInterpretationContext(), "appender-ref", attrs);
        AppenderRefModel arm = (AppenderRefModel) model;

        // Assert
        assertNull(arm.getRef());
    }

    @Test
    public void validPreconditions_returnsTrueWhenRefPresent() throws Exception {
        // Arrange
        AppenderRefAction action = new AppenderRefAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "someRef");

        // Act
        boolean result = action.validPreconditions(createInterpretationContext(),
                                                    "appender-ref",
                                                    attrs);

        // Assert
        assertTrue(result);
    }

    @Test
    public void validPreconditions_returnsFalseWhenRefMissing() throws Exception {
        // Arrange
        AppenderRefAction action = new AppenderRefAction();
        AttributesImpl attrs = new AttributesImpl(); // empty

        // Act
        boolean result = action.validPreconditions(createInterpretationContext(),
                                                    "appender-ref",
                                                    attrs);

        // Assert
        assertFalse(result);
    }

    // -----------------------------------------------------------------
    // 2. EDGE‑CASE / EXCEPTION TESTS
    // -----------------------------------------------------------------

    @Test
    public void buildCurrentModel_withEmptyRefValue_storesEmptyString() throws Exception {
        AppenderRefAction action = new AppenderRefAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "");

        Model model = action.buildCurrentModel(createInterpretationContext(), "appender-ref", attrs);
        AppenderRefModel arm = (AppenderRefModel) model;

        assertEquals("", arm.getRef());
    }

    @Test
    public void buildCurrentModel_withWhitespaceRefValue_storesWhitespace() throws Exception {
        AppenderRefAction action = new AppenderRefAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "   ");

        Model model = action.buildCurrentModel(createInterpretationContext(), "appender-ref", attrs);
        AppenderRefModel arm = (AppenderRefModel) model;

        assertEquals("   ", arm.getRef());
    }

    @Test
    public void validPreconditions_withNullAttributes_returnsFalseAndDoesNotThrow() throws Exception {
        AppenderRefAction action = new AppenderRefAction();

        boolean result = action.validPreconditions(createInterpretationContext(),
                                                    "appender-ref",
                                                    null);

        assertFalse(result);
    }

    @Test
    public void validPreconditions_withNullContext_returnsFalseAndDoesNotThrow() throws Exception {
        AppenderRefAction action = new AppenderRefAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "ref");

        boolean result = action.validPreconditions(null,
                                                    "appender-ref",
                                                    attrs);

        assertFalse(result);
    }

    @Test
    public void validPreconditions_withEmptyRefValue_returnsFalse() throws Exception {
        AppenderRefAction action = new AppenderRefAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "");

        boolean result = action.validPreconditions(createInterpretationContext(),
                                                    "appender-ref",
                                                    attrs);

        // Depending on the validator implementation an empty value may be considered invalid.
        // The contract we can assert is that the method does not throw and returns a boolean.
        // Here we expect *false* because an empty reference is not useful.
        assertFalse(result);
    }

    @Test
    public void validPreconditions_withExtraIrrelevantAttributes_ignoresThem() throws Exception {
        AppenderRefAction action = new AppenderRefAction();
        AttributesImpl attrs = new AttributesImpl();
        // required ref attribute
        attrs.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "validRef");
        // extra attributes that should be ignored by the validator
        attrs.addAttribute("", "", "some-other-attr", "CDATA", "value");

        boolean result = action.validPreconditions(createInterpretationContext(),
                                                    "appender-ref",
                                                    attrs);

        assertTrue(result);
    }

    // -----------------------------------------------------------------
    // 3. VERIFICATION THAT NO UNEXPECTED EXCEPTIONS ARE THROWN
    // -----------------------------------------------------------------

    @Test
    public void buildCurrentModel_neverThrowsException_evenWithMalformedAttributes() {
        AppenderRefAction action = new AppenderRefAction();
        // Create a malformed Attributes implementation that throws on getValue.
        Attributes malformed = new Attributes() {
            public int getLength() { return 1; }
            public String getURI(int index) { return ""; }
            public String getLocalName(int index) { return ""; }
            public String getQName(int index) { return ""; }
            public String getType(int index) { return "CDATA"; }
            public String getValue(int index) { return null; }
            public int getIndex(String uri, String localName) { return -1; }
            public int getIndex(String qName) { return -1; }
            public String getType(String uri, String localName) { return null; }
            public String getType(String qName) { return null; }
            public String getValue(String uri, String localName) { return null; }
            public String getValue(String qName) { return null; }
        };

        // The method should simply treat the missing value as null.
        Model model = action.buildCurrentModel(createInterpretationContext(), "appender-ref", malformed);
        assertNotNull(model);
        assertThat(model, instanceOf(AppenderRefModel.class));
        assertNull(((AppenderRefModel) model).getRef());
    }
}
