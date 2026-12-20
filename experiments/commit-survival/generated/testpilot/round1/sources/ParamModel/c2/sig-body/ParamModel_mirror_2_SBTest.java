package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_mirror_2_SBTest {

    @Test
    public void testMirror() {
        // Arrange: create a source ParamModel with a specific value
        ParamModel source = new ParamModel();
        source.value = "expectedValue";

        // Create a target ParamModel with a different initial value
        ParamModel target = new ParamModel();
        target.value = "initialValue";

        // Act: mirror the source into the target
        target.mirror(source);

        // Assert: the target's value should now match the source's value
        assertEquals("The value field should be copied from source to target",
                     "expectedValue", target.value);

        // Also ensure that the source's value remains unchanged
        assertEquals("The source value should stay the same after mirroring",
                     "expectedValue", source.value);
    }
}
