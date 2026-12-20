package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link Model#getBodyText()}.
 */
public class Model_getBodyText_17_STest {

    @Test
    public void testGetBodyText() throws Exception {
        // 1. Verify the default state (no body text set)
        Model defaultModel = new Model();
        assertThat("Default body text should be null", defaultModel.getBodyText(),
                Matchers.nullValue());

        // 2. Inject a known value via reflection and verify the getter returns it
        Model model = new Model();

        // The field name is assumed to be 'bodyText' – adjust if the actual name differs.
        Field bodyTextField = Model.class.getDeclaredField("bodyText");
        bodyTextField.setAccessible(true);
        String expected = "Sample body text for testing";
        bodyTextField.set(model, expected);

        // Assert that getBodyText returns the value we injected
        assertThat("getBodyText should return the injected value", model.getBodyText(),
                Matchers.is(expected));
    }
}
