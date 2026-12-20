package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingPolicyBase#getParentsRawFileProperty()}.
 */
public class RollingPolicyBase_getParentsRawFileProperty_10_STest {

    @Test
    public void testGetParentsRawFileProperty() {
        // Create a mock of the abstract class that calls real methods.
        RollingPolicyBase rp = Mockito.mock(RollingPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // Invoke the method under test.
        String actual = rp.getParentsRawFileProperty();

        // Verify that the returned value matches the constant defined in FileAppender.
        assertEquals("The property name should be the one defined in FileAppender",
                FileAppender.PARENT_RAW_FILE_PROPERTY, actual);
        assertNotNull("The returned property name must not be null", actual);
        assertFalse("The returned property name must not be empty", actual.isEmpty());
    }
}
