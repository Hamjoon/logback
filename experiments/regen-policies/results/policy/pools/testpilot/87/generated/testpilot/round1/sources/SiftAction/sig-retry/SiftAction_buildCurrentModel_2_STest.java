package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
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
    public void testBuildCurrentModel() throws Exception {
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

        // The concrete discriminator class is not part of the public API, so we
        // use reflection to verify that it carries the expected key and defaultValue.
        try {
            java.lang.reflect.Method getKeyMethod = discriminator.getClass().getMethod("getKey");
            java.lang.reflect.Method getDefaultValueMethod = discriminator.getClass().getMethod("getDefaultValue");

            Object key = getKeyMethod.invoke(discriminator);
            Object defaultValue = getDefaultValueMethod.invoke(discriminator);

            assertEquals("Discriminator key should be taken from the 'key' attribute",
                    "myKey", key);
            assertEquals("Discriminator defaultValue should be taken from the 'defaultValue' attribute",
                    "myDefault", defaultValue);
        } catch (NoSuchMethodException e) {
            fail("Discriminator model does not expose expected getter methods: " + e.getMessage());
        }
    }
}
