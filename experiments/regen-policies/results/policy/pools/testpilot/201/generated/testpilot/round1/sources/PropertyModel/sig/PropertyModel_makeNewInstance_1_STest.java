package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyModel_makeNewInstance_1_STest {

    /**
     * A thin concrete subclass that simply exposes the protected {@code makeNewInstance}
     * method as a public one so that we can invoke it from the test.
     */
    private static class TestablePropertyModel extends PropertyModel {
        public PropertyModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance of the testable subclass
        TestablePropertyModel original = new TestablePropertyModel();

        // Act: invoke the protected method via the public wrapper
        PropertyModel newInstance = original.invokeMakeNewInstance();

        // Assert: a new, non‑null instance is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);

        // The returned instance must be a distinct object (not the same reference)
        assertNotSame("makeNewInstance() should return a new object", original, newInstance);

        // It should be an instance of PropertyModel (or a subclass thereof)
        assertThat(newInstance, instanceOf(PropertyModel.class));

        // Assuming PropertyModel has a 'name' property that defaults to null,
        // verify that the freshly created instance has default state.
        // If the actual PropertyModel defines other default fields, they can be added here.
        // For safety we use reflection to check that all declared fields are null or default.
        for (java.lang.reflect.Field field : PropertyModel.class.getDeclaredFields()) {
            field.setAccessible(true);
            try {
                Object value = field.get(newInstance);
                // Primitive fields get boxed; we only care that reference types are null.
                if (!field.getType().isPrimitive()) {
                    assertNull("Field '" + field.getName() + "' should be null in a fresh instance",
                               value);
                }
            } catch (IllegalAccessException e) {
                fail("Unable to access field '" + field.getName() + "': " + e.getMessage());
            }
        }
    }
}
