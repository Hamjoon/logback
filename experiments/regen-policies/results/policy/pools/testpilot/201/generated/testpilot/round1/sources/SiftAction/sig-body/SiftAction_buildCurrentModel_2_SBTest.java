package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class SiftAction_buildCurrentModel_2_SBTest {

    /**
     * Subclass that makes the protected {@code buildCurrentModel} method public
     * so it can be invoked from the test.
     */
    private static class TestableSiftAction extends SiftAction {
        @Override
        public Model buildCurrentModel(SaxEventInterpretationContext interpretationContext,
                                       String localName,
                                       Attributes attributes) {
            // delegate to the original protected implementation
            return super.buildCurrentModel(interpretationContext, localName, attributes);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange: create mocks for the parameters that the method receives.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        TestableSiftAction action = new TestableSiftAction();

        // Act: invoke the method under test.
        Model result = action.buildCurrentModel(mockContext, "sift", mockAttributes);

        // Assert: the method should return a non‑null SiftModel instance.
        assertNotNull("Returned model should not be null", result);
        assertThat("Returned model should be a SiftModel", result, instanceOf(SiftModel.class));

        // Verify that the method does not interact with the supplied mocks.
        Mockito.verifyNoInteractions(mockContext, mockAttributes);
    }
}
