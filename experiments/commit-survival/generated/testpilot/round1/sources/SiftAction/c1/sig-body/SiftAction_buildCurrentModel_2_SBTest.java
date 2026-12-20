package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SiftAction_buildCurrentModel_2_SBTest {

    /**
     * A thin subclass that exposes the protected {@code buildCurrentModel} method as public
     * so that it can be invoked from the test.
     */
    private static class TestableSiftAction extends SiftAction {
        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx,
                                           String localName,
                                           Attributes attrs) {
            return super.buildCurrentModel(ctx, localName, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange: create mocks for the parameters required by the method.
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String dummyLocalName = "sift";

        TestableSiftAction action = new TestableSiftAction();

        // Act: invoke the method under test.
        Model firstModel = action.callBuildCurrentModel(mockContext, dummyLocalName, mockAttributes);
        Model secondModel = action.callBuildCurrentModel(mockContext, dummyLocalName, mockAttributes);

        // Assert: the returned model must be a non‑null SiftModel instance.
        assertNotNull("The model should not be null", firstModel);
        assertTrue("The model should be an instance of SiftModel",
                firstModel instanceof SiftModel);

        // Assert: each call should produce a new instance (no caching).
        assertNotSame("Each invocation should return a distinct model instance",
                firstModel, secondModel);

        // Additional type safety check.
        assertEquals("The concrete class should be SiftModel",
                SiftModel.class, firstModel.getClass());
    }
}
