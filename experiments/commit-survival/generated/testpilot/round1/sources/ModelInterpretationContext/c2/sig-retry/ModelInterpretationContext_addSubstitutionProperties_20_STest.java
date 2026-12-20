package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.util.Properties;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ModelInterpretationContext_addSubstitutionProperties_20_STest {

    @Test
    public void testAddSubstitutionProperties() throws Exception {
        // Arrange – create a mock Context (no behaviour needed for this test)
        Context mockContext = mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // First set of properties
        Properties first = new Properties();
        first.setProperty("keyA", "valueA1");
        first.setProperty("keyB", "valueB1");
        mic.addSubstitutionProperties(first);

        // Verify that the first properties are present
        assertEquals("valueA1", mic.getSubstitutionProperty("keyA"));
        assertEquals("valueB1", mic.getSubstitutionProperty("keyB"));
        assertNull(mic.getSubstitutionProperty("keyC")); // not present yet

        // Second set of properties – overrides keyB and adds keyC
        Properties second = new Properties();
        second.setProperty("keyB", "valueB2"); // override
        second.setProperty("keyC", "valueC2");
        mic.addSubstitutionProperties(second);

        // Verify that the map now contains the merged/overridden values
        assertEquals("valueA1", mic.getSubstitutionProperty("keyA")); // unchanged
        assertEquals("valueB2", mic.getSubstitutionProperty("keyB")); // overridden
        assertEquals("valueC2", mic.getSubstitutionProperty("keyC")); // newly added
    }
}
