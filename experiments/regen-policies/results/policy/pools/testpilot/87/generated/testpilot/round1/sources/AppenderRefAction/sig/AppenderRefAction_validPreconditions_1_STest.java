package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.LoggerModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

/**
 * Tests for {@link AppenderRefAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 */
public class AppenderRefAction_validPreconditions_1_STest {

    /**
     * Exposes the protected {@code validPreconditions} method for testing.
     */
    private static class TestableAppenderRefAction extends AppenderRefAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ic, String name, Attributes attrs) {
            return super.validPreconditions(ic, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // --------------------------------------------------------------------
        // 1. Happy path – parent is an AppenderAttachable (LoggerModel) and
        //    the required "ref" attribute is present.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxHappy = Mockito.mock(SaxEventInterpretationContext.class);
        LoggerModel loggerModel = new LoggerModel(); // implements AppenderAttachableModel
        Mockito.when(ctxHappy.peekObject()).thenReturn(loggerModel);

        AttributesImpl attrsHappy = new AttributesImpl();
        attrsHappy.addAttribute("", "", JoranConstants.REF_ATTRIBUTE, "CDATA", "myAppender");

        TestableAppenderRefAction action = new TestableAppenderRefAction();
        assertTrue("Preconditions should be satisfied when parent is AppenderAttachable and ref attribute exists",
                action.callValidPreconditions(ctxHappy, "appender-ref", attrsHappy));

        // --------------------------------------------------------------------
        // 2. Failure – parent does NOT implement AppenderAttachableModel.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxBadParent = Mockito.mock(SaxEventInterpretationContext.class);
        Model genericModel = new Model(); // plain Model, not AppenderAttachable
        Mockito.when(ctxBadParent.peekObject()).thenReturn(genericModel);

        // Re‑use the same attributes (ref present)
        assertFalse("Preconditions must fail when parent is not AppenderAttachable",
                action.callValidPreconditions(ctxBadParent, "appender-ref", attrsHappy));

        // --------------------------------------------------------------------
        // 3. Failure – missing required "ref" attribute.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ctxMissingRef = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(ctxMissingRef.peekObject()).thenReturn(loggerModel); // correct parent

        AttributesImpl attrsMissingRef = new AttributesImpl(); // no attributes added

        assertFalse("Preconditions must fail when the required 'ref' attribute is missing",
                action.callValidPreconditions(ctxMissingRef, "appender-ref", attrsMissingRef));
    }
}
