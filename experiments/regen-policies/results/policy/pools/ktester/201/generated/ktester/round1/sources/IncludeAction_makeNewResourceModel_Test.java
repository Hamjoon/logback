package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ResourceModel;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class IncludeAction_makeNewResourceModel_Test {

    private TestableIncludeAction includeAction;

    /**
     * Concrete subclass that makes the protected {@code makeNewResourceModel()}
     * method visible for direct testing.
     */
    private static class TestableIncludeAction extends IncludeAction {

        public ResourceModel invokeMakeNewResourceModel() {
            return super.makeNewResourceModel();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        includeAction = new TestableIncludeAction();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance reference
        includeAction = null;
    }

    @Test
    void makeNewResourceModel_returnsIncludeModelInstance() {
        // given – the includeAction instance is prepared in @BeforeEach
        // when
        ResourceModel result = includeAction.invokeMakeNewResourceModel();
        // then
        assertNotNull(result, "The returned ResourceModel should not be null");
        assertTrue(result instanceof IncludeModel, "The returned ResourceModel should be an instance of IncludeModel");
        // Additionally verify the exact type
        assertEquals(IncludeModel.class, result.getClass(), "The concrete class of the returned object should be IncludeModel");
    }

    @Test
    void makeNewResourceModel_instanceIdentity_twoCallsReturnDistinctObjects() {
        // when
        ResourceModel first = includeAction.invokeMakeNewResourceModel();
        ResourceModel second = includeAction.invokeMakeNewResourceModel();
        // then
        assertNotNull(first, "First call must not return null");
        assertNotNull(second, "Second call must not return null");
        assertNotSame(first, second, "Two successive calls should return distinct IncludeModel instances");
    }

    @Test
    void makeNewResourceModel_typeExactness_classNameIsExactlyIncludeModel() {
        // when
        ResourceModel result = includeAction.invokeMakeNewResourceModel();
        // then
        assertEquals("IncludeModel", result.getClass().getSimpleName(), "Runtime class name must be exactly 'IncludeModel'");
        // Also ensure it is not a subclass or proxy
        assertEquals(IncludeModel.class, result.getClass(), "The class should be the concrete IncludeModel class");
    }

    @Test
    void makeNewResourceModel_accessViaReflection_returnsValidIncludeModel() throws Exception {
        // Obtain the protected method via reflection
        Method method = IncludeAction.class.getDeclaredMethod("makeNewResourceModel");
        method.setAccessible(true);
        // when – invoke on the testable subclass instance
        Object result = method.invoke(includeAction);
        // then
        assertNotNull(result, "Reflection call must not return null");
        assertTrue(result instanceof IncludeModel, "Reflection call should return an IncludeModel instance");
        assertTrue(result instanceof ResourceModel, "Reflection call should return an object assignable to ResourceModel");
        assertEquals(IncludeModel.class, result.getClass(), "Returned object's concrete class must be IncludeModel");
    }

    @Test
    void makeNewResourceModel_noException_methodCompletesSuccessfully() {
        // then – assert that no exception is thrown during execution
        assertDoesNotThrow(() -> {
            includeAction.invokeMakeNewResourceModel();
        }, "makeNewResourceModel() should complete without throwing any exception");
    }
}
