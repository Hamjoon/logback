package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_hashCode_11_SBTest {

    @Test
    public void testHashCode() {
        // Create a PropertyModel and initialise its fields
        PropertyModel model = new PropertyModel();
        model.setFile("config.xml");
        model.setResource("classpath:logback.xml");
        model.setScopeStr("local");
        model.setValue("someValue");

        // Hash code must be stable when the object is not mutated
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();
        assertEquals("hashCode should be stable across invocations", firstHash, secondHash);

        // Changing a field that participates in the hash calculation must change the hash code
        model.setValue("differentValue");
        int alteredHash = model.hashCode();
        assertNotEquals("hashCode should change when a contributing field changes", firstHash, alteredHash);

        // Revert the change and verify that the original hash code is restored
        model.setValue("someValue");
        int restoredHash = model.hashCode();
        assertEquals("hashCode should be restored after reverting the field", firstHash, restoredHash);
    }
}
