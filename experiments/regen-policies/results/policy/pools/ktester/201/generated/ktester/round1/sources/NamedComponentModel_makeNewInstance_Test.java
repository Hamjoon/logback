package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NamedComponentModel_makeNewInstance_Test {

    @Test
    void makeNewInstance_shouldReturnNewNamedComponentModel() throws Exception {
        // GIVEN: an existing NamedComponentModel instance (default state)
        NamedComponentModel original = new NamedComponentModel();
        // WHEN: we invoke the protected makeNewInstance() via reflection
        Method makeNewInstanceMethod = NamedComponentModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstanceMethod.setAccessible(true);
        Object result = makeNewInstanceMethod.invoke(original);
        // THEN: a new instance of NamedComponentModel is returned
        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof NamedComponentModel, "Result should be an instance of NamedComponentModel");
        NamedComponentModel newInstance = (NamedComponentModel) result;
        // It must be a different object than the original (different reference)
        assertNotSame(original, newInstance, "makeNewInstance should create a distinct object");
        // The newly created instance should have its default state:
        // - name field should be null (as in a freshly constructed instance)
        assertNull(newInstance.getName(), "New instance should have a null name by default");
        // Additional sanity checks (optional but improve confidence):
        // - hashCode should not be equal to the original's hashCode (unlikely but possible;
        //   we only assert that the objects are not the same reference, not that hashCodes differ)
        // - toString should contain the class name, indicating a proper object state
        assertTrue(newInstance.toString().contains("NamedComponentModel"), "toString should contain class name for debugging purposes");
    }
}
