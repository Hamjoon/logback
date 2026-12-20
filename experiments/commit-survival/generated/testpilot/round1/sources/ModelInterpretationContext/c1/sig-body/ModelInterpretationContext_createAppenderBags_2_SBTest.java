package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_createAppenderBags_2_SBTest {

    @Test
    public void testCreateAppenderBags() throws Exception {
        // Arrange: mock the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // Act: create the interpretation context and invoke the method under test
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);
        // sanity‑check: the map should not contain the keys before the call
        Field objectMapField = ModelInterpretationContext.class.getDeclaredField("objectMap");
        objectMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> objectMapBefore = (Map<String, Object>) objectMapField.get(mic);
        assertFalse("objectMap should not contain APPENDER_BAG before creation",
                objectMapBefore.containsKey(JoranConstants.APPENDER_BAG));
        assertFalse("objectMap should not contain APPENDER_REF_BAG before creation",
                objectMapBefore.containsKey(JoranConstants.APPENDER_REF_BAG));

        // invoke the method under test
        mic.createAppenderBags();

        // Assert: the map now contains the expected entries
        @SuppressWarnings("unchecked")
        Map<String, Object> objectMapAfter = (Map<String, Object>) objectMapField.get(mic);
        assertTrue("objectMap must contain APPENDER_BAG after creation",
                objectMapAfter.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue("objectMap must contain APPENDER_REF_BAG after creation",
                objectMapAfter.containsKey(JoranConstants.APPENDER_REF_BAG));

        // Verify the types of the stored values
        Object appenderBag = objectMapAfter.get(JoranConstants.APPENDER_BAG);
        Object appenderRefBag = objectMapAfter.get(JoranConstants.APPENDER_REF_BAG);

        assertTrue("APPENDER_BAG should be a Map", appenderBag instanceof Map);
        assertTrue("APPENDER_REF_BAG should be a Map", appenderRefBag instanceof Map);

        // The created maps should be empty
        @SuppressWarnings("unchecked")
        Map<String, Appender<?>> appenderMap = (Map<String, Appender<?>>) appenderBag;
        @SuppressWarnings("unchecked")
        Map<String, AppenderAttachable<?>> appenderRefMap = (Map<String, AppenderAttachable<?>>) appenderRefBag;

        assertTrue("APPENDER_BAG map should be empty", appenderMap.isEmpty());
        assertTrue("APPENDER_REF_BAG map should be empty", appenderRefMap.isEmpty());
    }
}
