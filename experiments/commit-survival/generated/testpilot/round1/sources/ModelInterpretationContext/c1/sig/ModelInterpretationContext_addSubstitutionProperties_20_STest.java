package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.util.Properties;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ModelInterpretationContext_addSubstitutionProperties_20_STest {

    @Test
    public void testAddSubstitutionProperties() throws Exception {
        // Arrange: create a ModelInterpretationContext with a dummy Context
        Context dummyContext = org.mockito.Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(dummyContext);

        // Prepare a Properties instance with a couple of entries
        Properties props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");

        // Act: add the substitution properties
        mic.addSubstitutionProperties(props);

        // Use reflection to obtain the private field that stores the substitution properties
        Field subPropsField = ModelInterpretationContext.class.getDeclaredField("substitutionProperties");
        subPropsField.setAccessible(true);
        Properties storedProps = (Properties) subPropsField.get(mic);

        // Assert: the stored properties contain the entries we added
        assertNotNull("Substitution properties should not be null after adding", storedProps);
        assertEquals("value1", storedProps.getProperty("key1"));
        assertEquals("value2", storedProps.getProperty("key2"));

        // Add another set of properties that overrides an existing key
        Properties moreProps = new Properties();
        moreProps.setProperty("key2", "newValue2");
        moreProps.setProperty("key3", "value3");
        mic.addSubstitutionProperties(moreProps);

        // Re‑fetch the field (the same instance is reused)
        Properties updatedProps = (Properties) subPropsField.get(mic);
        assertEquals("newValue2", updatedProps.getProperty("key2")); // overridden
        assertEquals("value3", updatedProps.getProperty("key3"));   // newly added
        assertEquals("value1", updatedProps.getProperty("key1"));   // unchanged
    }
}
