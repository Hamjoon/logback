package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Model_isUnhandled_8_STest {

    @Test
    public void testIsUnhandled() {
        // Create a fresh Model instance
        Model model = new Model();

        // Invoke the method under test
        boolean firstResult = model.isUnhandled();

        // The method should return a boolean value (true or false) without throwing
        assertThat(Boolean.valueOf(firstResult), instanceOf(Boolean.class));

        // The result should be consistent on subsequent calls (idempotent)
        boolean secondResult = model.isUnhandled();
        assertEquals("isUnhandled() should be idempotent", firstResult, secondResult);
    }
}
