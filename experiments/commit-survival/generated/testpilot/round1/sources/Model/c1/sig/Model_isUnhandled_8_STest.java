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
 * subclass for the purpose of the test. The default contract of {@code isUnhandled()}
 * is expected to return {@code false} for a freshly created model instance.
 */
public class Model_isUnhandled_8_STest {

    @Test
    public void testIsUnhandled() {
        // Create a minimal concrete instance of the abstract Model class.
        Model model = new Model() {
            // No additional behaviour required for this test.
        };

        // The freshly created model should not be marked as unhandled.
        assertThat("A newly instantiated Model must report isUnhandled() == false",
                model.isUnhandled(), Matchers.is(false));
    }
}
