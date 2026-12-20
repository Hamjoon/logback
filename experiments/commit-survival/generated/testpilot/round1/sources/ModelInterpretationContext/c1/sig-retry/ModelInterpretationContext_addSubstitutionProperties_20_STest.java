package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.util.Properties;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ModelInterpretationContext_addSubstitutionProperties_20_STest {

    @Test
    public void testAddSubstitutionProperties() throws Exception {
        // Arrange: create a ModelInterpretationContext with a dummy Context
        Context dummyContext = mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(dummyContext);

        // Prepare a Properties instance with a couple of entries
        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");

        // Act: add the substitution properties
        mic.addSubstitutionProperties(props);

        // Assert: the stored properties are visible through the public API
        assertEquals("value1", mic.getProperty("key1"));
        assertEquals("value2", mic.getProperty("key2"));

        // Add another set of properties that overrides an existing key
        Properties moreProps = new Properties();
        moreProps.setProperty("key2", "newValue2");
        moreProps.setProperty("key3", "value3");
        mic.addSubstitutionProperties(moreProps);

        // Verify that the new values are reflected and the old ones are unchanged where appropriate
        assertEquals("newValue2", mic.getProperty("key2")); // overridden
        assertEquals("value3", mic.getProperty("key3"));   // newly added
        assertEquals("value1", mic.getProperty("key1"));   // unchanged
    }
}
