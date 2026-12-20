package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingPolicyBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link RollingPolicyBase#getParentsRawFileProperty()}.
 */
public class RollingPolicyBase_getParentsRawFileProperty_10_STest {

    @Test
    public void testGetParentsRawFileProperty() {
        // Create a mock of the abstract class that calls real methods.
        RollingPolicyBase policy = Mockito.mock(RollingPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // Invoke the method under test.
        String propertyName = policy.getParentsRawFileProperty();

        // Verify the expected property name.
        assertNotNull("The property name should not be null", propertyName);
        assertEquals("FILE", propertyName);
    }
}
