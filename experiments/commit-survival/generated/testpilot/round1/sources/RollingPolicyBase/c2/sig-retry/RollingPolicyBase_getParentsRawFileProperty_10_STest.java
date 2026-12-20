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

        // The expected property name is defined by Logback as "parentRawFile".
        // In some Logback versions the constant is not publicly exposed, so we use the literal.
        String expected = "parentRawFile";

        // Verify that the returned value matches the expected constant.
        assertEquals("The property name should be the one defined in FileAppender",
                expected, actual);
        assertNotNull("The returned property name must not be null", actual);
        assertFalse("The returned property name must not be empty", actual.isEmpty());
    }
}
