package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests the protected {@code buildCurrentModel} method of {@link SiftAction}.
 * The method is exercised via a concrete subclass that exposes it as a public
 * method. The test verifies that a {@link SiftModel} instance is returned
 * regardless of the supplied arguments.
 */
public class SiftAction_buildCurrentModel_2_SBTest {

    /**
     * Simple subclass that makes the protected {@code buildCurrentModel} method
     * publicly accessible for testing.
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
        // Arrange: create mocks for the parameters (their state is irrelevant)
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String dummyLocalName = "sift";

        TestableSiftAction action = new TestableSiftAction();

        // Act: invoke the method under test
        Model result = action.buildCurrentModel(mockContext, dummyLocalName, mockAttributes);

        // Assert: result must be a non‑null SiftModel instance
        assertNotNull("The returned model should not be null", result);
        assertThat("The returned model should be a SiftModel", result, instanceOf(SiftModel.class));

        // Additional sanity check: a second call returns a distinct object
        Model secondResult = action.buildCurrentModel(mockContext, dummyLocalName, mockAttributes);
        assertNotSame("Each invocation should produce a new SiftModel instance", result, secondResult);
    }
}
