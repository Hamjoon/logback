package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_hashCode_6_SBTest {

    @Test
    public void testHashCode() {
        // Create two instances with the same className
        ComponentModel model1 = new ComponentModel();
        ComponentModel model2 = new ComponentModel();

        // Both use the same class name
        model1.setClassName("com.example.Foo");
        model2.setClassName("com.example.Foo");

        // Their hash codes should be equal because all relevant state is identical
        assertEquals("Hash codes must be equal for identical state", model1.hashCode(), model2.hashCode());

        // Change the className of the second model
        model2.setClassName("com.example.Bar");

        // Now the hash codes must differ (very high probability)
        assertNotEquals("Hash codes should differ when className differs", model1.hashCode(), model2.hashCode());

        // Verify that hashCode is consistent across multiple invocations
        int firstCall = model1.hashCode();
        int secondCall = model1.hashCode();
        assertEquals("hashCode must be consistent across calls", firstCall, secondCall);
    }
}
