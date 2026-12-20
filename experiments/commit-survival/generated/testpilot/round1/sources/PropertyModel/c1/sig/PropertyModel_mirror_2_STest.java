package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_mirror_2_STest {

    @Test
    public void testMirror() {
        // Create a source PropertyModel and populate it with test data
        PropertyModel source = new PropertyModel();
        source.setName("myProp");
        source.setValue("myValue");
        source.setScope("context");

        // Create a target PropertyModel with different initial values
        PropertyModel target = new PropertyModel();
        target.setName("oldName");
        target.setValue("oldValue");
        target.setScope("oldScope");

        // Call the protected mirror method (accessible because the test is in the same package)
        target.mirror(source);

        // Verify that all relevant fields have been copied from source to target
        assertEquals("myProp", target.getName());
        assertEquals("myValue", target.getValue());
        assertEquals("context", target.getScope());
    }
}
