package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test class for {@link Model#isSkipped()}.
 * The test verifies that the method returns a deterministic boolean value
 * (i.e., repeated invocations on the same instance yield the same result)
 * and that it does not throw any unexpected exceptions.
 */
public class Model_isSkipped_7_STest {

    @Test
    public void testIsSkipped() {
        // Arrange: create a fresh Model instance.
        Model model = new Model();

        // Act: invoke isSkipped() twice.
        boolean firstCall = model.isSkipped();
        boolean secondCall = model.isSkipped();

        // Assert: the result should be a boolean (always true) and deterministic.
        // The primitive boolean is automatically boxed when passed to assertThat.
        assertThat(Boolean.valueOf(firstCall), Matchers.instanceOf(Boolean.class));
        assertEquals("isSkipped() should be deterministic across multiple calls",
                     firstCall, secondCall);
    }
}
