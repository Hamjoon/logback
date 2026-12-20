package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_createAppenderBags_2_STest {

    /**
     * Walks the class hierarchy to find a {@code private} field with the given name.
     *
     * @param clazz the class to start the search from
     * @param name  the field name
     * @return the {@link Field} object, already made accessible
     * @throws NoSuchFieldException if the field cannot be found in the hierarchy
     */
    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                Field f = current.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    @Test
    public void testCreateAppenderBags() throws Exception {
        // Arrange – create a ModelInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Use reflection to access the (possibly inherited) private fields that hold the bags
        Field appenderBagField = findField(ModelInterpretationContext.class, "appenderBag");
        Field appenderAttachableBagField = findField(ModelInterpretationContext.class, "appenderAttachableBag");

        // Pre‑condition: the bags should be null before creation
        assertNull("appenderBag should be null before creation", appenderBagField.get(mic));
        assertNull("appenderAttachableBag should be null before creation", appenderAttachableBagField.get(mic));

        // Act – create the bags
        mic.createAppenderBags();

        // Retrieve the created bags
        @SuppressWarnings("unchecked")
        Map<String, Appender<?>> appenderBag = (Map<String, Appender<?>>) appenderBagField.get(mic);
        @SuppressWarnings("unchecked")
        Map<String, ?> appenderAttachableBag = (Map<String, ?>) appenderAttachableBagField.get(mic);

        // Assert – both bags are non‑null and initially empty
        assertNotNull("appenderBag must be instantiated", appenderBag);
        assertNotNull("appenderAttachableBag must be instantiated", appenderAttachableBag);
        assertTrue("appenderBag must be empty after creation", appenderBag.isEmpty());
        assertTrue("appenderAttachableBag must be empty after creation", appenderAttachableBag.isEmpty());

        // Add a dummy entry to the appenderBag to verify idempotence
        Appender<?> dummyAppender = Mockito.mock(Appender.class);
        appenderBag.put("dummy", dummyAppender);
        assertEquals("dummy entry must be present", 1, appenderBag.size());

        // Act again – calling createAppenderBags a second time should not replace the existing maps
        mic.createAppenderBags();

        // Retrieve the bags again
        @SuppressWarnings("unchecked")
        Map<String, Appender<?>> appenderBagAfter = (Map<String, Appender<?>>) appenderBagField.get(mic);
        @SuppressWarnings("unchecked")
        Map<String, ?> appenderAttachableBagAfter = (Map<String, ?>) appenderAttachableBagField.get(mic);

        // Assert – the same instances are retained and the dummy entry is still present
        assertSame("appenderBag instance must be the same after second call", appenderBag, appenderBagAfter);
        assertSame("appenderAttachableBag instance must be the same after second call", appenderAttachableBag, appenderAttachableBagAfter);
        assertEquals("dummy entry must survive second call", 1, appenderBagAfter.size());
        assertTrue("dummy key must still be present", appenderBagAfter.containsKey("dummy"));
    }
}
