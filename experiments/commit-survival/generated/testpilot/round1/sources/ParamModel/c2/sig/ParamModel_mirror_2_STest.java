package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_mirror_2_STest {

    @Test
    public void testMirror() {
        // Create a source ParamModel with known state
        ParamModel source = new ParamModel();
        source.setName("sourceName");
        source.setValue("sourceValue");

        // Create a target ParamModel with different initial state
        ParamModel target = new ParamModel();
        target.setName("targetName");
        target.setValue("targetValue");

        // Perform the mirror operation
        target.mirror(source);

        // Verify that the target now reflects the source's state
        assertEquals("sourceName", target.getName());
        assertEquals("sourceValue", target.getValue());
    }
}
