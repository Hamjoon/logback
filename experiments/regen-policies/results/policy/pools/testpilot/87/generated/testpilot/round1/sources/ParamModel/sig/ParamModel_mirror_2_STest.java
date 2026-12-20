package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_mirror_2_STest {

    @Test
    public void testMirror() {
        // Arrange: create a source ParamModel with known state
        ParamModel source = new ParamModel();
        source.setName("sourceName");
        source.setValue("sourceValue");

        // Arrange: create a target ParamModel with different initial state
        ParamModel target = new ParamModel();
        target.setName("targetName");
        target.setValue("targetValue");

        // Act: mirror the source into the target (protected, but accessible in same package)
        target.mirror(source);

        // Assert: the target's fields have been overwritten by the source's values
        assertEquals("sourceName", target.getName());
        assertEquals("sourceValue", target.getValue());
    }
}
