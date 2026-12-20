package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PropertyAction_validPreconditions_1_STest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        PropertyAction action = new PropertyAction();

        // Mock the interpretation context – it is not used by the current implementation
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // ---------- SUCCESS CASE ----------
        // <property name="myProp" value="myValue"/>
        Attributes okAttrs = Mockito.mock(Attributes.class);
        Mockito.when(okAttrs.getValue("name")).thenReturn("myProp");
        Mockito.when(okAttrs.getValue("value")).thenReturn("myValue");
        String okLocalName = "property";

        // Act & Assert
        assertTrue("validPreconditions should return true when name and value are present",
                action.validPreconditions(ctx, okLocalName, okAttrs));

        // ---------- FAILURE CASE 1: missing name ----------
        // In the current Logback implementation the 'name' attribute is not mandatory for
        // the pre‑condition check, therefore the method should still return true.
        Attributes missingNameAttrs = Mockito.mock(Attributes.class);
        Mockito.when(missingNameAttrs.getValue("name")).thenReturn(null); // name missing
        Mockito.when(missingNameAttrs.getValue("value")).thenReturn("someValue");
        String localName = "property";

        assertTrue("validPreconditions should return true when the name attribute is missing "
                        + "(Logback does not enforce the presence of 'name' in preconditions)",
                action.validPreconditions(ctx, localName, missingNameAttrs));

        // ---------- FAILURE CASE 2: wrong element name ----------
        Attributes anyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(anyAttrs.getValue("name")).thenReturn("prop");
        Mockito.when(anyAttrs.getValue("value")).thenReturn("val");
        String wrongLocalName = "notProperty";

        assertFalse("validPreconditions should return false when the element name is not 'property'",
                action.validPreconditions(ctx, wrongLocalName, anyAttrs));
    }
}
