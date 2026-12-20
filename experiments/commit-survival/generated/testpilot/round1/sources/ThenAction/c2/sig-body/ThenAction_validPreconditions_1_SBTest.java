package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThenAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Arrange
        ThenAction thenAction = new ThenAction();

        // mock the interpretation context – we only need it to receive possible error messages
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // 1) Zero attributes → should be valid
        Attributes emptyAttrs = new AttributesImpl(); // no attributes added
        boolean resultEmpty = thenAction.validPreconditions(mockContext, "empty", emptyAttrs);
        assertThat("validPreconditions should return true when there are no attributes", resultEmpty, is(true));
        // no error should be reported
        Mockito.verify(mockContext, Mockito.never()).addError(Mockito.anyString());

        // 2) One attribute → should be invalid
        AttributesImpl oneAttr = new AttributesImpl();
        oneAttr.addAttribute("", "attr", "attr", "CDATA", "value");
        boolean resultOne = thenAction.validPreconditions(mockContext, "one", oneAttr);
        assertThat("validPreconditions should return false when attributes are present", resultOne, is(false));
        // an error should be reported exactly once
        Mockito.verify(mockContext, Mockito.times(1)).addError(Mockito.contains("attributes"));
    }
}
