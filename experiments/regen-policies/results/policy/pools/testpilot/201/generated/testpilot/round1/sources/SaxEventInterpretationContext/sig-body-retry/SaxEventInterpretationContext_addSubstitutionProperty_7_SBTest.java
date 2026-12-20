package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Test for {@link SaxEventInterpretationContext#addSubstitutionProperty(String, String)}.
 * The current implementation throws {@link UnsupportedOperationException},
 * so the test verifies that this exception is indeed thrown.
 */
public class SaxEventInterpretationContext_addSubstitutionProperty_7_SBTest {

    @Test(expected = UnsupportedOperationException.class)
    public void testAddSubstitutionProperty() {
        // Arrange: create a SaxEventInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        // The constructor expects a SaxEventInterpreter, not a Model.
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext interpretationContext =
                new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // Act: invoke the method under test
        interpretationContext.addSubstitutionProperty("testKey", "testValue");

        // Assert: exception is expected (handled by the @Test annotation)
    }
}
