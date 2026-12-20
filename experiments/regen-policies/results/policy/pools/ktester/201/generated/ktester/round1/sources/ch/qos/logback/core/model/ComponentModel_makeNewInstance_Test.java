package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ComponentModel_makeNewInstance_Test {

    private TestableComponentModel modelUnderTest;

    /**
     * Simple subclass that makes the protected method publicly accessible.
     */
    private static class TestableComponentModel extends ComponentModel {

        @Override
        public ComponentModel makeNewInstance() {
            // Call the original implementation.
            return super.makeNewInstance();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        modelUnderTest = new TestableComponentModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC (not strictly necessary).
        modelUnderTest = null;
    }

    @Test
    void makeNewInstance_returnsDistinctComponentModel() {
        // given
        ComponentModel original = modelUnderTest;
        // when
        ComponentModel newInstance = modelUnderTest.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance should not return null");
        assertInstanceOf(ComponentModel.class, newInstance, "Returned object should be an instance of ComponentModel");
        assertNotSame(original, newInstance, "makeNewInstance should return a new object, not the original");
        // The newly created instance should have default state (className == null)
        assertNull(newInstance.getClassName(), "New instance should have a null className by default");
    }
}
