package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;

/**
 * Test for {@link HostClassAndPropertyDouble#getHostClass()}.
 */
public class HostClassAndPropertyDouble_getHostClass_1_STest {

    @Test
    public void testGetHostClass() {
        // Arrange: create an instance with a known host class
        Class<?> expectedHostClass = java.util.ArrayList.class;
        HostClassAndPropertyDouble hostClassAndProperty = new HostClassAndPropertyDouble(expectedHostClass, "size");

        // Act: retrieve the host class via the method under test
        Class<?> actualHostClass = hostClassAndProperty.getHostClass();

        // Assert: the returned class should be exactly the one supplied at construction
        assertThat(actualHostClass, sameInstance(expectedHostClass));
    }
}
