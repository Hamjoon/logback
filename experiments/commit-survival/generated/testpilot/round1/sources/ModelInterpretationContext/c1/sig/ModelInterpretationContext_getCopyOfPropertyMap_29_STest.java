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

import java.util.Map;

/**
 * Tests for {@link ModelInterpretationContext#getCopyOfPropertyMap()}.
 */
public class ModelInterpretationContext_getCopyOfPropertyMap_29_STest {

    @Test
    public void testGetCopyOfPropertyMap() {
        // Arrange: create a ModelInterpretationContext and add a couple of properties.
        ModelInterpretationContext mic = new ModelInterpretationContext();
        mic.addProperty("key1", "value1");
        mic.addProperty("key2", "value2");

        // Act: obtain a copy of the internal property map.
        Map<String, String> copyMap = mic.getCopyOfPropertyMap();

        // Assert: the copy contains the same entries as the original.
        assertEquals(2, copyMap.size());
        assertEquals("value1", copyMap.get("key1"));
        assertEquals("value2", copyMap.get("key2"));

        // Assert: the returned map is a different instance (i.e., a true copy).
        assertNotSame(mic.getCopyOfPropertyMap(), copyMap);

        // Modify the copy and verify that the original context is unaffected.
        copyMap.remove("key1");
        assertTrue(copyMap.containsKey("key2"));
        assertFalse(copyMap.containsKey("key1"));

        // The original property map inside ModelInterpretationContext should still contain both entries.
        Map<String, String> originalMapAfterModification = mic.getCopyOfPropertyMap();
        assertEquals(2, originalMapAfterModification.size());
        assertEquals("value1", originalMapAfterModification.get("key1"));
        assertEquals("value2", originalMapAfterModification.get("key2"));
    }
}
