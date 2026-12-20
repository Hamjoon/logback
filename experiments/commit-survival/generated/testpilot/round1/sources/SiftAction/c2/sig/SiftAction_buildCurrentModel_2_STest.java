package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import static org.junit.Assert.*;

import static org.mockito.Mockito.*;

public class SiftAction_buildCurrentModel_2_STest {

    /**
     * Helper subclass that makes the protected {@code buildCurrentModel} method
     * accessible for the test.
     */
    private static class TestableSiftAction extends SiftAction {
        Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                      String localName,
                                      Attributes attrs) {
            return super.buildCurrentModel(ctx, localName, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange: mock the required parameters.
        SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = mock(Attributes.class);
        String localName = "sift";

        TestableSiftAction action = new TestableSiftAction();

        // Act: invoke the protected method via the testable subclass.
        Model model = action.invokeBuildCurrentModel(mockContext, localName, mockAttributes);

        // Assert: the returned model must be a SiftModel and must be freshly created.
        assertNotNull("The model should not be null", model);
        assertThat("The model should be an instance of SiftModel", model, instanceOf(SiftModel.class));

        // Additional sanity checks – the newly created SiftModel should have no
        // discriminator set and no nested appender models.
        SiftModel siftModel = (SiftModel) model;
        assertNull("Discriminator should be null on a freshly built SiftModel", siftModel.getDiscriminator());
        assertTrue("Appender models list should be empty on a freshly built SiftModel",
                siftModel.getAppenderModels().isEmpty());
    }
}
