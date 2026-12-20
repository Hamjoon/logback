package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Model#addText(String)}.
 */
public class Model_addText_18_STest {

    @Test
    public void testAddText() {
        // Arrange: create a fresh Model instance and a sample text.
        Model model = new Model();
        String sampleText = "Hello Logback!";

        // Act: add the sample text to the model.
        model.addText(sampleText);

        // Assert: the model's string representation should contain the added text.
        // Most Model implementations expose their content via toString(); if not,
        // the test will fail, indicating a mismatch between the contract and the
        // implementation.
        assertThat("Model should contain the added text", model.toString(),
                Matchers.containsString(sampleText));
    }
}
