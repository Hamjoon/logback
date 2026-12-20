package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_mirror_3_STest {

    @Test
    public void testMirror() throws Exception {
        // create source model and populate it
        Model source = new Model();
        source.setName("sourceName");
        source.setValue("sourceValue");
        source.setInError(true);
        source.setErrorMsg("sourceError");

        // create a child for the source model
        Model sourceChild = new Model();
        sourceChild.setName("childName");
        sourceChild.setValue("childValue");
        source.addChild(sourceChild);

        // create target model with different initial state
        Model target = new Model();
        target.setName("targetName");
        target.setValue("targetValue");
        target.setInError(false);
        target.setErrorMsg(null);

        // invoke the protected mirror method (accessible because we are in the same package)
        target.mirror(source);

        // verify that simple properties have been copied
        assertEquals("sourceName", target.getName());
        assertEquals("sourceValue", target.getValue());
        assertTrue(target.isInError());
        assertEquals("sourceError", target.getErrorMsg());

        // verify that children have been mirrored (shallow copy of the list)
        assertNotNull(target.getChildren());
        assertEquals(1, target.getChildren().size());
        Model mirroredChild = target.getChildren().get(0);
        assertEquals("childName", mirroredChild.getName());
        assertEquals("childValue", mirroredChild.getValue());
    }
}
