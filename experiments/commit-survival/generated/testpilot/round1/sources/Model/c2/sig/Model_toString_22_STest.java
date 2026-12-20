package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Model#toString()} implementation.
 *
 * The test verifies that:
 * <ul>
 *   <li>The method does not return {@code null}.</li>
 *   <li>The returned string is not empty after trimming.</li>
 *   <li>The string representation contains the simple class name {@code "Model"} – a
 *       reasonable expectation for a {@code toString()} implementation that includes
 *       type information.</li>
 * </ul>
 *
 * This approach works regardless of the internal state of {@link Model} because the
 * contract of {@code toString()} is to provide a human‑readable description of the
 * object, typically including its class name.
 */
public class Model_toString_22_STest {

    @Test
    public void testToString() {
        // Arrange: create a fresh Model instance.
        Model model = new Model();

        // Act: invoke the method under test.
        String result = model.toString();

        // Assert: basic sanity checks on the result.
        assertNotNull("Model#toString() should never return null", result);
        assertFalse("Model#toString() should not return an empty string",
                result.trim().isEmpty());

        // The string representation should contain the simple class name.
        assertThat("Model#toString() should contain the class name 'Model'",
                result, Matchers.containsString("Model"));
    }
}
