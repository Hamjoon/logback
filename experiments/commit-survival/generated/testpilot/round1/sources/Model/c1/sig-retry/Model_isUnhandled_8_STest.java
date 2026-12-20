package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Model#isUnhandled()}.
 *
 * The {@code Model} class is abstract, therefore we create an anonymous concrete
 * subclass for the purpose of the test. According to the current implementation,
 * a freshly created model instance reports {@code isUnhandled()} as {@code true}.
 */
public class Model_isUnhandled_8_STest {

    @Test
    public void testIsUnhandled() {
        // Create a minimal concrete instance of the abstract Model class.
        Model model = new Model() {
            // No additional behaviour required for this test.
        };

        // The freshly created model should be marked as unhandled according to the
        // implementation of Model.isUnhandled().
        assertThat("A newly instantiated Model must report isUnhandled() == true",
                model.isUnhandled(), Matchers.is(true));
    }
}
