package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SequenceNumberGeneratorAction_validPreconditions_2_SBTest {

    /**
     * Tests {@link SequenceNumberGeneratorAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
     * <p>
     * The method delegates to {@code PreconditionValidator.validateClassAttribute()} and returns the
     * validator's {@code isValid()} result.  The validator checks that a {@code class} attribute is present
     * and that the referenced class can be loaded.  Therefore we verify three scenarios:
     * <ul>
     *   <li>a valid class name – the method should return {@code true}</li>
     *   <li>an invalid (non‑existent) class name – the method should return {@code false}</li>
     *   <li>no {@code class} attribute – the method should return {@code false}</li>
     * </ul>
     */
    @Test
    public void testValidPreconditions() {
        // Arrange
        SequenceNumberGeneratorAction action = new SequenceNumberGeneratorAction();
        SaxEventInterpretationContext context = Mockito.mock(SaxEventInterpretationContext.class);
        String elementName = "sequenceNumberGenerator";

        // 1. Valid class attribute (java.lang.String can always be loaded)
        Attributes validAttrs = new SimpleAttributes("class", "java.lang.String");
        boolean validResult = action.validPreconditions(context, elementName, validAttrs);
        assertTrue("validPreconditions should return true for a loadable class", validResult);

        // 2. Invalid class attribute (non‑existent class)
        Attributes invalidAttrs = new SimpleAttributes("class", "non.existent.FooBar");
        boolean invalidResult = action.validPreconditions(context, elementName, invalidAttrs);
        assertFalse("validPreconditions should return false for an unloadable class", invalidResult);

        // 3. Missing class attribute
        Attributes missingAttrs = new SimpleAttributes(); // empty attribute set
        boolean missingResult = action.validPreconditions(context, elementName, missingAttrs);
        assertFalse("validPreconditions should return false when the class attribute is missing", missingResult);
    }

    /**
     * Minimal {@link Attributes} implementation used only for the tests above.
     * It stores attribute name/value pairs and returns them via {@code getValue(String)}.
     */
    private static class SimpleAttributes implements Attributes {
        private final String[] names;
        private final String[] values;

        SimpleAttributes(String... nameValuePairs) {
            if (nameValuePairs.length % 2 != 0) {
                throw new IllegalArgumentException("Even number of arguments required (name/value pairs)");
            }
            int size = nameValuePairs.length / 2;
            this.names = new String[size];
            this.values = new String[size];
            for (int i = 0; i < size; i++) {
                this.names[i] = nameValuePairs[2 * i];
                this.values[i] = nameValuePairs[2 * i + 1];
            }
        }

        @Override public int getLength() { return names.length; }

        @Override public String getURI(int index) { return ""; }

        @Override public String getLocalName(int index) { return ""; }

        @Override public String getQName(int index) { return names[index]; }

        @Override public String getType(int index) { return "CDATA"; }

        @Override public String getValue(int index) { return values[index]; }

        @Override public int getIndex(String uri, String localName) { return -1; }

        @Override public int getIndex(String qName) {
            for (int i = 0; i < names.length; i++) {
                if (names[i].equals(qName)) {
                    return i;
                }
            }
            return -1;
        }

        @Override public String getType(String uri, String localName) { return "CDATA"; }

        @Override public String getType(String qName) { return "CDATA"; }

        @Override public String getValue(String uri, String localName) { return null; }

        @Override public String getValue(String qName) {
            int idx = getIndex(qName);
            return idx >= 0 ? values[idx] : null;
        }
    }
}
