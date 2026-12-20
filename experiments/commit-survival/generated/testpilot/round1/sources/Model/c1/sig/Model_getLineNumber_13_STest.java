package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Model_getLineNumber_13_STest {

    @Test
    public void testGetLineNumber() {
        // Create a fresh Model instance
        Model model = new Model();

        // Verify the default line number (logback uses -1 to indicate “unknown”)
        assertThat("Default line number should be -1", model.getLineNumber(),
                Matchers.equalTo(-1));

        // Set a specific line number and verify the getter returns it
        int expectedLineNumber = 57;
        model.setLineNumber(expectedLineNumber);
        assertThat("Getter should return the line number that was set",
                model.getLineNumber(), Matchers.is(expectedLineNumber));
    }
}
