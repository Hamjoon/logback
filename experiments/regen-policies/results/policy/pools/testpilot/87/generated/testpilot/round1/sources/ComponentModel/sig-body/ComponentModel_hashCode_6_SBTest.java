package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ComponentModel_hashCode_6_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create first instance and set its className
        ComponentModel modelA = new ComponentModel();
        Field classNameField = ComponentModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(modelA, "com.example.Foo");

        // Create second instance with the same className
        ComponentModel modelB = new ComponentModel();
        classNameField.set(modelB, "com.example.Foo");

        // Create third instance with a different className
        ComponentModel modelC = new ComponentModel();
        classNameField.set(modelC, "com.example.Bar");

        // Hash code should be consistent for the same object
        int hashA1 = modelA.hashCode();
        int hashA2 = modelA.hashCode();
        assertEquals("hashCode should be consistent across invocations", hashA1, hashA2);

        // Objects with identical state (same className) should have equal hash codes
        assertEquals("Objects with same className should have equal hashCodes", modelA.hashCode(), modelB.hashCode());

        // Objects with different state should (very likely) have different hash codes
        // We don't assert inequality strictly because hash collisions are possible,
        // but we check that they are not equal in this concrete case.
        assertNotEquals("Objects with different className should have different hashCodes", modelA.hashCode(), modelC.hashCode());
    }
}
