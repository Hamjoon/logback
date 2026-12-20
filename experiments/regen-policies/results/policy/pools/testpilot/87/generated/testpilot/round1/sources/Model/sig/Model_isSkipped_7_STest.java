package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#isSkipped()}.
 *
 * The test verifies the default value of {@code isSkipped()} and that the
 * internal {@code skipped} flag can be changed via reflection (the
 * {@code Model} class does not expose a public mutator). This approach works
 * for both concrete and abstract {@code Model} implementations.
 */
public class Model_isSkipped_7_STest {

    @Test
    public void testIsSkipped() throws Exception {
        // Create an instance of Model. If Model is abstract, an anonymous subclass is used.
        Model model = new Model() {};

        // By contract the model should not be skipped initially.
        assertFalse("Model should not be skipped by default", model.isSkipped());

        // Use reflection to flip the private 'skipped' flag to true.
        Field skippedField = Model.class.getDeclaredField("skipped");
        skippedField.setAccessible(true);
        skippedField.setBoolean(model, true);

        // Now isSkipped() must return true.
        assertTrue("Model should report skipped after flag is set", model.isSkipped());
    }
}
