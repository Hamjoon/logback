package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#isSkipped()}.
 *
 * The {@code Model} class contains a private {@code boolean skip} field that
 * determines the result of {@code isSkipped()}.  The default value of this
 * field is {@code false}.  This test verifies the default behaviour and also
 * confirms that changing the field via reflection influences the method
 * outcome.
 */
public class Model_isSkipped_7_STest {

    @Test
    public void testIsSkipped() throws Exception {
        // Create a concrete instance of Model (it is abstract in the library)
        Model model = new Model() {};

        // By default the model should not be skipped.
        assertFalse("Model should not be skipped by default", model.isSkipped());

        // Use reflection to flip the private 'skip' flag to true.
        Field skipField = Model.class.getDeclaredField("skip");
        skipField.setAccessible(true);
        skipField.setBoolean(model, true);

        // Now isSkipped() must reflect the changed state.
        assertTrue("Model should be reported as skipped after flag change", model.isSkipped());
    }
}
