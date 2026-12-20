package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.DiscriminatorModel;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code buildCurrentModel} method of {@link SiftAction}.
 * The test lives in the same package, therefore it can invoke the protected
 * method directly.
 */
public class SiftAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SiftAction action = new SiftAction();
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "key", "CDATA", "myKey");
        attrs.addAttribute("", "", "defaultValue", "CDATA", "myDefault");

        // Act
        Model model = action.buildCurrentModel(ctx, "sift", attrs);

        // Assert
        assertTrue("Returned model should be a SiftModel", model instanceof SiftModel);
        SiftModel siftModel = (SiftModel) model;

        Model discriminator = siftModel.getDiscriminator();
        assertNotNull("Discriminator model must not be null", discriminator);
        assertTrue("Discriminator should be a DiscriminatorModel",
                discriminator instanceof DiscriminatorModel);

        DiscriminatorModel discModel = (DiscriminatorModel) discriminator;
        assertEquals("Discriminator key should be taken from the 'key' attribute",
                "myKey", discModel.getKey());
        assertEquals("Discriminator defaultValue should be taken from the 'defaultValue' attribute",
                "myDefault", discModel.getDefaultValue());
    }
}
