package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit test for {@link Model#isUnhandled()}.
 *
 * <p>This test verifies the default behaviour of a freshly instantiated {@code Model}
 * instance. According to the current Logback implementation, a newly created model
 * is marked as unhandled, therefore {@code isUnhandled()} is expected to return
 * {@code true}.</p>
 */
public class Model_isUnhandled_8_STest {

    @Test
    public void testIsUnhandled() {
        // Arrange: create a new Model instance
        Model model = new Model();

        // Act: invoke the method under test
        boolean unhandled = model.isUnhandled();

        // Assert: the default state should be 'unhandled' (i.e., true)
        assertThat("A newly created Model should be unhandled", unhandled, Matchers.is(true));
    }
}
