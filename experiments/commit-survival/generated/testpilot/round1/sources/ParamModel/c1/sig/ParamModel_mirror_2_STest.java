package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_mirror_2_STest {

    @Test
    public void testMirror() {
        // Create a target ParamModel with initial values
        ParamModel target = new ParamModel();
        target.setName("oldName");
        target.setValue("oldValue");
        target.setScope("oldScope");

        // Create a source ParamModel with new values
        ParamModel source = new ParamModel();
        source.setName("newName");
        source.setValue("newValue");
        source.setScope("newScope");

        // Invoke the protected mirror method (accessible because the test is in the same package)
        target.mirror(source);

        // Verify that all fields have been copied from source to target
        assertEquals("newName", target.getName());
        assertEquals("newValue", target.getValue());
        assertEquals("newScope", target.getScope());
    }
}
