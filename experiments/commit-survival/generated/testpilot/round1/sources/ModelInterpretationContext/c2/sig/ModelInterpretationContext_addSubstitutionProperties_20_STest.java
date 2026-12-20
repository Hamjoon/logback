package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.util.Properties;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ModelInterpretationContext_addSubstitutionProperties_20_STest {

    @Test
    public void testAddSubstitutionProperties() throws Exception {
        // Arrange – create a mock Context (no behaviour needed for this test)
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // First set of properties
        Properties first = new Properties();
        first.setProperty("keyA", "valueA1");
        first.setProperty("keyB", "valueB1");
        mic.addSubstitutionProperties(first);

        // Verify that the first properties are present
        assertEquals("valueA1", getSubstitutionProperty(mic, "keyA"));
        assertEquals("valueB1", getSubstitutionProperty(mic, "keyB"));
        assertNull(getSubstitutionProperty(mic, "keyC")); // not present yet

        // Second set of properties – overrides keyB and adds keyC
        Properties second = new Properties();
        second.setProperty("keyB", "valueB2"); // override
        second.setProperty("keyC", "valueC2");
        mic.addSubstitutionProperties(second);

        // Verify that the map now contains the merged/overridden values
        assertEquals("valueA1", getSubstitutionProperty(mic, "keyA")); // unchanged
        assertEquals("valueB2", getSubstitutionProperty(mic, "keyB")); // overridden
        assertEquals("valueC2", getSubstitutionProperty(mic, "keyC")); // newly added
    }

    /**
     * Helper that uses reflection to read the private {@code substitutionProperties}
     * field of {@link ModelInterpretationContext}. This avoids depending on any
     * public accessor that might change across versions.
     */
    private static String getSubstitutionProperty(ModelInterpretationContext mic, String key) throws Exception {
        Field field = ModelInterpretationContext.class.getDeclaredField("substitutionProperties");
        field.setAccessible(true);
        Properties props = (Properties) field.get(mic);
        return props.getProperty(key);
    }
}
