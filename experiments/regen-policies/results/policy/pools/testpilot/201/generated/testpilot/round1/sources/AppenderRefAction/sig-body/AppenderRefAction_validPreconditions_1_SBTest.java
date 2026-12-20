package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class AppenderRefAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        AppenderRefAction action = new AppenderRefAction();
        SaxEventInterpretationContext context = Mockito.mock(SaxEventInterpretationContext.class);

        // --------- case 1 : a valid "ref" attribute is present ----------
        Attributes attrsValid = Mockito.mock(Attributes.class);
        Mockito.when(attrsValid.getValue("ref")).thenReturn("myAppender");

        // Act
        boolean validResult = action.validPreconditions(context, "appender-ref", attrsValid);

        // Assert
        assertTrue("validPreconditions should return true when a non‑null ref attribute is supplied",
                validResult);

        // --------- case 2 : the "ref" attribute is missing (null) ----------
        Attributes attrsMissing = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissing.getValue("ref")).thenReturn(null);

        // Act
        boolean missingResult = action.validPreconditions(context, "appender-ref", attrsMissing);

        // Assert
        assertFalse("validPreconditions should return false when the ref attribute is missing",
                missingResult);
    }
}
