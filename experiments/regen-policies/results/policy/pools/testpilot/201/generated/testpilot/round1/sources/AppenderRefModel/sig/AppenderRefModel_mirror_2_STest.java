package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AppenderRefModel#mirror(Model)}.
 * The test verifies that the protected {@code mirror} method copies the
 * internal {@code ref} property from the source model to the target model.
 */
public class AppenderRefModel_mirror_2_STest {

    @Test
    public void testMirror() throws Exception {
        // Create a source AppenderRefModel and set its private "ref" field via reflection.
        AppenderRefModel source = new AppenderRefModel();
        Field refField = AppenderRefModel.class.getDeclaredField("ref");
        refField.setAccessible(true);
        String expectedRef = "myAppender";
        refField.set(source, expectedRef);

        // Create a target AppenderRefModel (initially with a different ref value).
        AppenderRefModel target = new AppenderRefModel();
        refField.set(target, "differentAppender");

        // Invoke the protected mirror method (accessible because the test class is in the same package).
        target.mirror(source);

        // Verify that the target's "ref" field now matches the source's value.
        String actualRef = (String) refField.get(target);
        assertEquals("The mirror method should copy the 'ref' property from the source model",
                     expectedRef, actualRef);
    }
}
