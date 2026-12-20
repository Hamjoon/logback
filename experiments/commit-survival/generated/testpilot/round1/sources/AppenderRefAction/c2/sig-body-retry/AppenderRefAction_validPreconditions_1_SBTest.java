package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AppenderRefAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // Set‑up a mock SaxEventInterpretationContext – this is what
        // PreconditionValidator expects.  We also provide a mutable error list
        // that the action can populate.
        // -----------------------------------------------------------------
        List<String> errorList = new ArrayList<>();
        SaxEventInterpretationContext sec = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(sec.getErrorList()).thenReturn(errorList);

        AppenderRefAction action = new AppenderRefAction();

        // -----------------------------------------------------------------
        // 1️⃣  A well‑formed <appender-ref> element (ref attribute present &
        //     non‑empty) must be accepted.
        // -----------------------------------------------------------------
        Attributes attrsValid = Mockito.mock(Attributes.class);
        Mockito.when(attrsValid.getValue("ref")).thenReturn("myAppender");

        boolean ok = action.validPreconditions(sec, "appender-ref", attrsValid);
        assertTrue("validPreconditions should return true when a non‑empty ref attribute is supplied", ok);
        // No errors should have been recorded.
        assertTrue("Error list must be empty for a valid configuration", errorList.isEmpty());

        // -----------------------------------------------------------------
        // 2️⃣  Missing ref attribute – the validator must reject the element.
        // -----------------------------------------------------------------
        Attributes attrsMissing = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissing.getValue("ref")).thenReturn(null);

        boolean notOk = action.validPreconditions(sec, "appender-ref", attrsMissing);
        assertFalse("validPreconditions should return false when the ref attribute is missing", notOk);
        // An appropriate error message must have been added.
        assertThat("Error list must contain a message about the missing ref attribute",
                errorList,
                hasItem(containsString("Missing \"ref\" attribute")));

        // -----------------------------------------------------------------
        // 3️⃣  Empty ref attribute – also invalid.
        // -----------------------------------------------------------------
        Attributes attrsEmpty = Mockito.mock(Attributes.class);
        Mockito.when(attrsEmpty.getValue("ref")).thenReturn("");

        boolean emptyOk = action.validPreconditions(sec, "appender-ref", attrsEmpty);
        assertFalse("validPreconditions should return false when the ref attribute is empty", emptyOk);
        assertThat("Error list must contain a message about the empty ref attribute",
                errorList,
                hasItem(containsString("\"ref\" attribute in <appender-ref> cannot be empty")));
    }
}
