package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;

/**
 * Unit test for {@link IncludeAction#begin(SaxEventInterpretationContext, String, org.xml.sax.Attributes)}.
 *
 * The test verifies that the {@code begin} method pushes a {@link SaxEventRecorder}
 * onto the {@link SaxEventInterpretationContext}'s object stack when an {@code <include>}
 * element with a {@code file} attribute is processed.
 */
public class IncludeAction_begin_1_STest {

    @Test
    public void testBegin() throws ActionException {
        // Arrange ------------------------------------------------------------
        IncludeAction action = new IncludeAction();

        // Use a deep‑stub mock so that any chained calls (e.g. ec.getInterpretationContext())
        // return harmless mocks and do not cause NPEs.
        SaxEventInterpretationContext ec = Mockito.mock(
                SaxEventInterpretationContext.class,
                Mockito.RETURNS_DEEP_STUBS);

        // Build an Attributes instance that contains a "file" attribute.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "file", "file", "CDATA", "test-include.xml");

        // Act ----------------------------------------------------------------
        action.begin(ec, "include", attrs);

        // Assert -------------------------------------------------------------
        // Verify that a SaxEventRecorder (or a subclass such as SaxEventRecorder) was
        // pushed onto the context's object stack.
        Mockito.verify(ec).pushObject(any(SaxEventRecorder.class));
    }
}
