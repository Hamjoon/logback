package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link ContextBase#putProperty(String, String)}.
 */
public class ContextBase_putProperty_4_STest {

    @Test
    public void testPutProperty() {
        // Arrange
        ContextBase context = new ContextBase();
        String key = "testKey";
        String firstValue = "firstValue";
        String secondValue = "secondValue";

        // No property initially
        assertNull("Property should be absent before any put", context.getProperty(key));

        // Act – first put
        context.putProperty(key, firstValue);

        // Assert – property stored
        assertEquals("Property should be stored after first put", firstValue, context.getProperty(key));

        // Act – second put (override existing value)
        context.putProperty(key, secondValue);

        // Assert – property overridden
        assertEquals("Property should be overridden by second put", secondValue, context.getProperty(key));

        // Act – remove property by putting null
        context.putProperty(key, null);

        // Assert – property removed
        assertNull("Property should be removed after putting null", context.getProperty(key));
    }
}
