package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link PreconditionValidator#addMissingAttributeError(String)}.
 */
public class PreconditionValidator_addMissingAttributeError_8_STest {

    @Test
    public void testAddMissingAttributeError() {
        // Arrange: create the required mocks for the PreconditionValidator constructor
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext mockIcn = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        String elementName = "testElement";

        // Create a testable validator that captures the error message
        TestablePreconditionValidator validator =
                new TestablePreconditionValidator(mockContextAware, mockIcn, elementName, mockAttrs);

        // Act: invoke the method under test
        validator.addMissingAttributeError("myAttribute");

        // Assert: the generated error message must match the expected format
        assertEquals("Missing required attribute [myAttribute]", validator.lastErrorMessage);
    }

    /**
     * A thin subclass of {@link PreconditionValidator} that captures the
     * message passed to {@code addError(String)} so that we can assert on it
     * without needing a full Logback context.
     */
    private static class TestablePreconditionValidator extends PreconditionValidator {
        String lastErrorMessage;

        TestablePreconditionValidator(ContextAware ca,
                                      SaxEventInterpretationContext ic,
                                      String elementName,
                                      Attributes attrs) {
            super(ca, ic, elementName, attrs);
        }

        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.lastErrorMessage = msg;
        }
    }
}
