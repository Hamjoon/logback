package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // Create a source NamedComponentModel and set its private 'name' field via reflection
        NamedComponentModel source = new NamedComponentModel();
        java.lang.reflect.Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(source, "sourceName");

        // Create a target NamedComponentModel with a different initial name
        NamedComponentModel target = new NamedComponentModel();
        nameField.set(target, "targetName");

        // Invoke the protected mirror method (accessible because the test is in the same package)
        target.mirror(source);

        // Verify that the target's name was overwritten with the source's name
        String resultingName = (String) nameField.get(target);
        assertEquals("sourceName", resultingName);
    }
}
