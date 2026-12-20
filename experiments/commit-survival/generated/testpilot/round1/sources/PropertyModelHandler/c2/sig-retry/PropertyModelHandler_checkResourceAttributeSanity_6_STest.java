package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertFalse;

/**
 * Tests for {@link PropertyModelHandler#checkResourceAttributeSanity(PropertyModel)}.
 *
 * The method should reject a {@link PropertyModel} that defines both a
 * {@code file} and a {@code resource} attribute – this is considered
 * nonsensical configuration. The test creates a mock {@code PropertyModel}
 * with both attributes set and verifies that the method returns {@code false}.
 */
public class PropertyModelHandler_checkResourceAttributeSanity_6_STest {

    @Test
    public void testCheckResourceAttributeSanity() {
        // Arrange: a PropertyModel that incorrectly defines both file and resource
        PropertyModel propertyModel = Mockito.mock(PropertyModel.class);
        Mockito.when(propertyModel.getFile()).thenReturn("someFile.xml");
        Mockito.when(propertyModel.getResource()).thenReturn("someResource.xml");

        // Provide a mock Context required by the handler's constructor
        Context context = Mockito.mock(Context.class);
        PropertyModelHandler handler = new PropertyModelHandler(context);

        // Act: invoke the sanity‑check method
        boolean sane = handler.checkResourceAttributeSanity(propertyModel);

        // Assert: the method must report the configuration as not sane
        assertFalse("PropertyModel with both file and resource should be considered not sane", sane);
    }
}
