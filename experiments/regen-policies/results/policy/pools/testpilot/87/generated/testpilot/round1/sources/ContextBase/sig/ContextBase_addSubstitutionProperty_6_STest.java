package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ContextBase_addSubstitutionProperty_6_STest {

    @Test
    public void testAddSubstitutionProperty() throws Exception {
        // Arrange
        ContextBase context = new ContextBase();

        // Act – first insertion
        context.addSubstitutionProperty("myKey", "firstValue");

        // Use reflection to obtain the private substitutionProperties map
        Field subPropsField = ContextBase.class.getDeclaredField("substitutionProperties");
        subPropsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> subProps = (Map<String, String>) subPropsField.get(context);

        // Assert – map contains the entry
        assertNotNull("substitutionProperties map should not be null", subProps);
        assertEquals("firstValue", subProps.get("myKey"));

        // Act – overwrite the same key with a new value
        context.addSubstitutionProperty("myKey", "secondValue");

        // Assert – the value is replaced
        assertEquals("secondValue", subProps.get("myKey"));

        // Additionally verify that the regular property map does NOT contain the substitution key
        // (ContextBase#getCopyOfPropertyMap returns the normal property map)
        assertFalse("Regular property map must not contain substitution key",
                context.getCopyOfPropertyMap().containsKey("myKey"));
    }
}
