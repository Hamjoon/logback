package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link TimestampModel#setScopeStr(String)}.
 * The test verifies that the supplied string is stored correctly in the
 * private {@code scopeStr} field.  It also checks that a {@code null}
 * argument is handled without throwing an exception and results in a
 * {@code null} field value.
 */
public class TimestampModel_setScopeStr_10_STest {

    @Test
    public void testSetScopeStr() throws Exception {
        // Arrange
        TimestampModel model = new TimestampModel();

        // Act & Assert for a regular non‑null value
        String expected = "myScope";
        model.setScopeStr(expected);

        Field field = TimestampModel.class.getDeclaredField("scopeStr");
        field.setAccessible(true);
        Object actual = field.get(model);
        assertEquals("The scopeStr field should contain the value passed to setScopeStr",
                     expected, actual);

        // Act & Assert for a null value
        model.setScopeStr(null);
        Object actualNull = field.get(model);
        assertNull("The scopeStr field should be null after setting a null value",
                   actualNull);
    }
}
