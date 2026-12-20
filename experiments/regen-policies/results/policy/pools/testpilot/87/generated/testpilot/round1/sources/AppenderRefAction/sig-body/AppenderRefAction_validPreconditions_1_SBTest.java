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

        // Mock the interpretation context – it is not consulted by the current implementation
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // 1) Missing "ref" attribute → should be invalid
        Attributes missingRef = Mockito.mock(Attributes.class);
        Mockito.when(missingRef.getValue("ref")).thenReturn(null);
        boolean resultMissing = action.validPreconditions(mockContext, "appender-ref", missingRef);
        assertFalse("validPreconditions should return false when the 'ref' attribute is missing", resultMissing);

        // 2) Empty "ref" attribute → should be invalid
        Attributes emptyRef = Mockito.mock(Attributes.class);
        Mockito.when(emptyRef.getValue("ref")).thenReturn("");
        boolean resultEmpty = action.validPreconditions(mockContext, "appender-ref", emptyRef);
        assertFalse("validPreconditions should return false when the 'ref' attribute is empty", resultEmpty);

        // 3) Proper non‑empty "ref" attribute → should be valid
        Attributes properRef = Mockito.mock(Attributes.class);
        Mockito.when(properRef.getValue("ref")).thenReturn("myAppender");
        boolean resultProper = action.validPreconditions(mockContext, "appender-ref", properRef);
        assertTrue("validPreconditions should return true when the 'ref' attribute is present and non‑empty", resultProper);
    }
}
