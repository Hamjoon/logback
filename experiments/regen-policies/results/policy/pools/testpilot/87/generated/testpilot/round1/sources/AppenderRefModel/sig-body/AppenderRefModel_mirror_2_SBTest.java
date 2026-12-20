package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code mirror(Model)} method of {@link AppenderRefModel}.
 * The test uses a small concrete subclass that exposes the protected method
 * via a public wrapper.
 */
public class AppenderRefModel_mirror_2_SBTest {

    /**
     * Simple concrete subclass that makes the protected {@code mirror} method
     * publicly accessible for testing.
     */
    private static class TestableAppenderRefModel extends AppenderRefModel {
        public void invokeMirror(AppenderRefModel that) {
            // The original method is protected, so we can call it directly.
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() throws Exception {
        // Arrange: create source and target models
        TestableAppenderRefModel source = new TestableAppenderRefModel();
        TestableAppenderRefModel target = new TestableAppenderRefModel();

        // Use reflection to set the private 'ref' field on the source model.
        // The field name in Logback's AppenderRefModel is 'ref'.
        Field refField = AppenderRefModel.class.getDeclaredField("ref");
        refField.setAccessible(true);
        String expectedRef = "myAppender";
        refField.set(source, expectedRef);

        // Act: invoke the protected mirror method via the public wrapper.
        target.invokeMirror(source);

        // Assert: the 'ref' field of the target must now equal the source's value.
        String actualRef = (String) refField.get(target);
        assertEquals("The 'ref' property should be copied from source to target",
                     expectedRef, actualRef);
    }
}
