package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Test for {@link ModelInterpretationContext#getImportMapCopy()}.
 */
public class ModelInterpretationContext_getImportMapCopy_31_STest {

    @Test
    public void testGetImportMapCopy() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a ModelInterpretationContext with mocked collaborators
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        PropertyContainer mockPropertyContainer = Mockito.mock(PropertyContainer.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Appender<?>> mockAppenderAttachable = Mockito.mock(AppenderAttachable.class);
        BeanDescriptionCache mockBeanDescriptionCache = Mockito.mock(BeanDescriptionCache.class);

        ModelInterpretationContext mic = new ModelInterpretationContext(
                mockContext,
                mockModel,
                mockPropertyContainer,
                mockAppenderAttachable,
                mockBeanDescriptionCache
        );

        // -----------------------------------------------------------------
        // Arrange – inject a known import map via reflection
        // -----------------------------------------------------------------
        Map<String, String> internalMap = new HashMap<>();
        internalMap.put("myKey", "myValue");

        Field importMapField = ModelInterpretationContext.class.getDeclaredField("importMap");
        importMapField.setAccessible(true);
        importMapField.set(mic, internalMap);

        // -----------------------------------------------------------------
        // Act – obtain a copy of the import map
        // -----------------------------------------------------------------
        Map<String, String> copy = mic.getImportMapCopy();

        // -----------------------------------------------------------------
        // Assert – the copy contains the expected entry and is a separate instance
        // -----------------------------------------------------------------
        assertThat(copy, Matchers.aMapWithSize(1));
        assertEquals("myValue", copy.get("myKey"));
        assertNotSame("The returned map must be a new copy, not the internal map",
                internalMap, copy);

        // -----------------------------------------------------------------
        // Act – mutate the returned copy
        // -----------------------------------------------------------------
        copy.put("newKey", "newValue");

        // -----------------------------------------------------------------
        // Assert – the internal map is unchanged (a second copy reflects the original state)
        // -----------------------------------------------------------------
        Map<String, String> secondCopy = mic.getImportMapCopy();
        assertNull("Modifying the returned map must not affect the internal map",
                secondCopy.get("newKey"));
        assertEquals("myValue", secondCopy.get("myKey"));
    }
}
