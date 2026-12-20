package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_createAppenderBags_2_SBTest {

    @Test
    public void testCreateAppenderBags() throws Exception {
        // Arrange: mock the required collaborators
        Model mockModel = Mockito.mock(Model.class);
        Context mockContext = Mockito.mock(Context.class);

        // Act: create the interpretation context and invoke the method under test
        // NOTE: the constructor expects (Context, Model) – the original test passed them in the wrong order.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);
        mic.createAppenderBags();

        // Use reflection to obtain the private 'objectMap' field from the superclass
        Field objectMapField = ModelInterpretationContext.class.getSuperclass()
                .getDeclaredField("objectMap");
        objectMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> objectMap = (Map<String, Object>) objectMapField.get(mic);

        // Assert: the map contains the two expected entries
        assertTrue("objectMap should contain APPENDER_BAG key",
                objectMap.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue("objectMap should contain APPENDER_REF_BAG key",
                objectMap.containsKey(JoranConstants.APPENDER_REF_BAG));

        // Verify the types of the stored values
        Object appenderBag = objectMap.get(JoranConstants.APPENDER_BAG);
        Object appenderRefBag = objectMap.get(JoranConstants.APPENDER_REF_BAG);

        assertTrue("APPENDER_BAG should be a Map",
                appenderBag instanceof Map);
        assertTrue("APPENDER_REF_BAG should be a Map",
                appenderRefBag instanceof Map);

        // Verify that the maps are empty and have the correct generic types (unchecked at runtime)
        @SuppressWarnings("unchecked")
        Map<String, Appender<?>> appenderMap = (Map<String, Appender<?>>) appenderBag;
        @SuppressWarnings("unchecked")
        Map<String, AppenderAttachable<?>> appenderRefMap = (Map<String, AppenderAttachable<?>>) appenderRefBag;

        assertTrue("Appender bag should be empty after creation", appenderMap.isEmpty());
        assertTrue("Appender ref bag should be empty after creation", appenderRefMap.isEmpty());
    }
}
