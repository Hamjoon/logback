package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_mirror_2_STest {

    @Test
    public void testMirror() {
        // Arrange – create a source ParamModel with known state
        ParamModel source = new ParamModel();
        source.setName("sourceName");
        source.setValue("sourceValue");

        // Arrange – create a target ParamModel with a different state
        ParamModel target = new ParamModel();
        target.setName("targetName");
        target.setValue("targetValue");

        // Act – mirror the source into the target
        target.mirror(source);

        // Assert – the target should now contain the source's data
        assertEquals("sourceName", target.getName());
        assertEquals("sourceValue", target.getValue());

        // Also assert that the source remains unchanged
        assertEquals("sourceName", source.getName());
        assertEquals("sourceValue", source.getValue());
    }
}
