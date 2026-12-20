package ch.qos.logback.core.joran.spi;

// ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble
// public Class<?> getHostClass()
public class HostClassAndPropertyDouble_getHostClass_1_STest {

    @Test
    public void testGetHostClass() {
        // Arrange: create an instance with a known host class
        Class<?> expectedHostClass = java.util.ArrayList.class;
        HostClassAndPropertyDouble hostClassAndProperty = new HostClassAndPropertyDouble(expectedHostClass, "size");

        // Act: retrieve the host class via the method under test
        Class<?> actualHostClass = hostClassAndProperty.getHostClass();

        // Assert: the returned class should be exactly the one supplied at construction
        assertThat(actualHostClass, Matchers.sameInstance(expectedHostClass));
    }
}
