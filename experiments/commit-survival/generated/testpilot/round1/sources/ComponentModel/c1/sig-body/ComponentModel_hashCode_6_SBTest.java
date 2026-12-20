package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ComponentModel#hashCode()}.
 */
public class ComponentModel_hashCode_6_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create two separate instances
        ComponentModel model1 = new ComponentModel();
        ComponentModel model2 = new ComponentModel();

        // Use reflection to set the private 'className' field
        Field classNameField = ComponentModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(model1, "com.example.Foo");
        classNameField.set(model2, "com.example.Foo");

        // Hash codes should be deterministic for the same object
        int hash1First = model1.hashCode();
        int hash1Second = model1.hashCode();
        assertEquals("hashCode must be deterministic", hash1First, hash1Second);

        // Since super.hashCode() (Object identity) differs between instances,
        // the overall hash codes must differ even though className is the same
        int hash2 = model2.hashCode();
        assertNotEquals("Different instances should have different hashCodes even with same className",
                hash1First, hash2);

        // Change the className of model1 and verify that its hashCode changes
        classNameField.set(model1, "com.example.Bar");
        int hash1AfterChange = model1.hashCode();
        assertNotEquals("Changing className must affect hashCode", hash1First, hash1AfterChange);
    }
}
