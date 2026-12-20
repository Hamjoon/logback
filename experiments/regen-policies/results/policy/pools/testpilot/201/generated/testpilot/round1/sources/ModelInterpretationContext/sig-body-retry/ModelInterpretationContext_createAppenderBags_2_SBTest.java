package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ModelInterpretationContext#createAppenderBags()}.
 */
public class ModelInterpretationContext_createAppenderBags_2_SBTest {

    @Test
    public void testCreateAppenderBags() throws Exception {
        // Arrange: mock the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // The constructor of ModelInterpretationContext expects a Context and a Model.
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Act: invoke the method under test
        mic.createAppenderBags();

        // Assert: inspect the private 'objectMap' field via reflection
        Field objectMapField = ModelInterpretationContext.class.getDeclaredField("objectMap");
        objectMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> objectMap = (Map<String, Object>) objectMapField.get(mic);

        assertNotNull("objectMap should not be null after createAppenderBags()", objectMap);
        assertTrue("objectMap must contain APPENDER_BAG key",
                objectMap.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue("objectMap must contain APPENDER_REF_BAG key",
                objectMap.containsKey(JoranConstants.APPENDER_REF_BAG));

        Object appenderBag = objectMap.get(JoranConstants.APPENDER_BAG);
        Object appenderRefBag = objectMap.get(JoranConstants.APPENDER_REF_BAG);

        // Verify the types are maps (the implementation uses HashMap)
        assertThat("APPENDER_BAG value should be a Map", appenderBag, Matchers.instanceOf(Map.class));
        assertThat("APPENDER_REF_BAG value should be a Map", appenderRefBag, Matchers.instanceOf(Map.class));

        // Verify the maps are initially empty
        @SuppressWarnings("unchecked")
        Map<String, Appender<?>> appenderBagMap = (Map<String, Appender<?>>) appenderBag;
        @SuppressWarnings("unchecked")
        Map<String, AppenderAttachable<?>> appenderRefBagMap = (Map<String, AppenderAttachable<?>>) appenderRefBag;

        assertTrue("APPENDER_BAG map should be empty after creation", appenderBagMap.isEmpty());
        assertTrue("APPENDER_REF_BAG map should be empty after creation", appenderRefBagMap.isEmpty());
    }
}
