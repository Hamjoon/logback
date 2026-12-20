package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Test for {@link RollingPolicyBase#getParentsRawFileProperty()}.
 */
public class RollingPolicyBase_getParentsRawFileProperty_10_STest {

    @Test
    public void testGetParentsRawFileProperty() throws Exception {
        // Mock a FileAppender that returns a known raw file property.
        FileAppender<?> mockAppender = Mockito.mock(FileAppender.class);
        Mockito.when(mockAppender.rawFileProperty()).thenReturn("FILE");

        // Create a mock of the abstract RollingPolicyBase that calls real methods.
        RollingPolicyBase<?> policy = Mockito.mock(RollingPolicyBase.class, Mockito.CALLS_REAL_METHODS);

        // Inject the mocked parent into the policy instance via reflection.
        Field parentField = RollingPolicyBase.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        parentField.set(policy, mockAppender);

        // Invoke the method under test.
        String propertyName = policy.getParentsRawFileProperty();

        // Verify the expected property name.
        assertNotNull("The property name should not be null", propertyName);
        assertEquals("FILE", propertyName);
    }
}
