package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Tests for {@link IncludeAction#begin(SaxEventInterpretationContext, String, Attributes)}.
 *
 * The {@code begin} method must reject an <include> element that does not specify a
 * {@code file} attribute. In that situation it throws an {@link ActionException}.
 */
public class IncludeAction_begin_1_STest {

    @Test(expected = ActionException.class)
    public void testBegin() throws Exception {
        // Arrange: create the action and mock the required collaborators.
        IncludeAction action = new IncludeAction();

        // The interpretation context is not used when the required attribute is missing,
        // but we still provide a mock to satisfy the method signature.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the SAX Attributes to return {@code null} for the "file" attribute,
        // simulating a malformed <include> element.
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Mockito.when(mockAttributes.getValue("file")).thenReturn(null);

        // Act: invoke the method under test. An ActionException is expected.
        action.begin(mockContext, "include", mockAttributes);

        // No assertions are needed because the {@code expected} attribute on @Test
        // verifies that the exception is thrown.
    }
}
