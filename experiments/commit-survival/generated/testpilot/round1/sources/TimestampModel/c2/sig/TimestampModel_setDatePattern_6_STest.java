package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link TimestampModel#setDatePattern(String)}.
 */
public class TimestampModel_setDatePattern_6_STest {

    @Test
    public void testSetDatePattern() {
        // Arrange: create a fresh model instance
        TimestampModel model = new TimestampModel();

        // Act & Assert: set a non‑null pattern and verify it is stored correctly
        String pattern = "yyyy-MM-dd HH:mm:ss,SSS";
        model.setDatePattern(pattern);
        assertEquals("The date pattern should be stored unchanged", pattern, model.getDatePattern());
        // also demonstrate Hamcrest usage
        assertThat("Hamcrest matcher should confirm the same value", model.getDatePattern(),
                Matchers.equalTo(pattern));

        // Act & Assert: set a null pattern and verify the getter returns null
        model.setDatePattern(null);
        assertNull("Setting a null pattern should result in a null getter value", model.getDatePattern());
    }
}
