package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SiftAction_buildCurrentModel_2_STest {

    @Test
    public void testBuildCurrentModel() throws Exception {
        // Arrange – mock the required collaborators
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("key")).thenReturn("myKey");
        Mockito.when(attrs.getValue("defaultValue")).thenReturn("myDefault");

        // Act – invoke the protected method (package‑private access is allowed)
        SiftAction action = new SiftAction();
        Model model = action.buildCurrentModel(ctx, "sift", attrs);

        // Assert – the returned model must be a SiftModel with the expected state
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of SiftModel", model instanceof SiftModel);
        SiftModel siftModel = (SiftModel) model;

        // Use reflection to read the private fields (the API does not expose getters)
        Field keyField = SiftModel.class.getDeclaredField("key");
        keyField.setAccessible(true);
        String key = (String) keyField.get(siftModel);
        assertEquals("myKey", key);

        Field defaultValueField = SiftModel.class.getDeclaredField("defaultValue");
        defaultValueField.setAccessible(true);
        String defaultValue = (String) defaultValueField.get(siftModel);
        assertEquals("myDefault", defaultValue);
    }
}
