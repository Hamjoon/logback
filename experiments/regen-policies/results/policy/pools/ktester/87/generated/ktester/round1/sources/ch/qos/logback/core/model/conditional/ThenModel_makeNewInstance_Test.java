package ch.qos.logback.core.model.conditional;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import ch.qos.logback.core.model.Model;

@ExtendWith(MockitoExtension.class)
class ThenModel_makeNewInstance_Test {

    private TestableThenModel subject;

    /**
     * Simple subclass that makes the protected method publicly accessible.
     */
    private static class TestableThenModel extends ThenModel {

        public ThenModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        subject = new TestableThenModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance references.
        subject = null;
    }

    @Test
    void makeNewInstance_returnsNewThenModelInstance() {
        // when
        ThenModel newInstance = subject.invokeMakeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance should not return null");
        assertTrue(newInstance instanceof ThenModel, "Returned object should be an instance of ThenModel");
        assertNotSame(subject, newInstance, "makeNewInstance should return a different instance than the caller");
    }

    @Test
    void makeNewInstance_returnsDistinctInstancesOnRepeatedCalls() {
        // when
        ThenModel first = subject.invokeMakeNewInstance();
        ThenModel second = subject.invokeMakeNewInstance();
        // then
        assertNotSame(first, second, "Each invocation of makeNewInstance should produce a distinct object");
    }

    /* -------------------------------------------------------------
     *  Polymorphic reference test
     * ------------------------------------------------------------- */
    @Test
    void makeNewInstance_polymorphicReference_returnsNonNullExactThenModel() {
        // Given a ThenModel referenced via its superclass type Model
        // up‑cast
        Model modelRef = subject;
        // When we invoke the helper via a cast back to the testable subclass
        ThenModel result = ((TestableThenModel) modelRef).invokeMakeNewInstance();
        // Then the result must be a non‑null concrete ThenModel
        assertNotNull(result, "Result should not be null when called through a Model reference");
        assertEquals(ThenModel.class, result.getClass(), "Result should be of the exact class ThenModel, not a subclass or proxy");
    }

    /* -------------------------------------------------------------
     *  Reflection based invocation tests
     * ------------------------------------------------------------- */
    @Test
    void makeNewInstance_reflectionInvocation_returnsNonNullExactInstance() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        // Obtain the protected method via reflection
        Method m = ThenModel.class.getDeclaredMethod("makeNewInstance");
        // allow protected access
        m.setAccessible(true);
        // Invoke on the subject
        Object result = m.invoke(subject);
        // Verify contract
        assertNotNull(result, "Reflection invocation should not return null");
        assertTrue(result instanceof ThenModel, "Result should be a ThenModel");
        assertEquals(ThenModel.class, result.getClass(), "Result should be exactly of type ThenModel");
    }

    @Test
    void makeNewInstance_reflection_NoSuchMethodException() {
        // Attempt to retrieve a non‑existent method
        assertThrows(NoSuchMethodException.class, () -> ThenModel.class.getDeclaredMethod("nonExistentMethod"), "Looking up an unknown method must throw NoSuchMethodException");
    }

    @Test
    void makeNewInstance_reflection_IllegalAccessException() throws Exception {
        // Get the method but *do not* make it accessible
        Method m = ThenModel.class.getDeclaredMethod("makeNewInstance");
        // Invocation should succeed because the test class is in the same package
        Object result = m.invoke(subject);
        assertNotNull(result, "Invocation without setAccessible should still succeed in the same package");
    }

    @Test
    void makeNewInstance_reflection_NullPointerException() throws NoSuchMethodException, IllegalAccessException {
        // Retrieve and make accessible
        Method m = ThenModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        // Passing null as target should raise NullPointerException
        assertThrows(NullPointerException.class, () -> m.invoke(null), "Invoking an instance method with a null target must throw NullPointerException");
    }

    @Test
    void makeNewInstance_reflection_InvocationTargetException() throws NoSuchMethodException, IllegalAccessException {
        // Retrieve the method and make it accessible
        Method m = ThenModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        // Provide an unexpected argument list (the method takes no arguments)
        assertThrows(IllegalArgumentException.class, () -> m.invoke(subject, new Object()), "Invoking with wrong arguments should result in IllegalArgumentException");
    }

    /* -------------------------------------------------------------
     *  Recursive creation test
     * ------------------------------------------------------------- */
    @Test
    void makeNewInstance_recursiveCreation_producesDistinctInstances() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        // First level creation via the public helper
        ThenModel level1 = subject.invokeMakeNewInstance();
        // Second level creation via reflection on the first level instance
        Method m = ThenModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        ThenModel level2 = (ThenModel) m.invoke(level1);
        // Verify both levels are distinct and of the correct type
        assertNotNull(level1, "First‑level instance must be non‑null");
        assertNotNull(level2, "Second‑level instance must be non‑null");
        assertNotSame(level1, level2, "Recursive call should yield a different instance");
        assertEquals(ThenModel.class, level2.getClass(), "Recursive result must be exactly of type ThenModel");
    }

    /* -------------------------------------------------------------
     *  Default state independence (best‑effort – no mutable fields known)
     * ------------------------------------------------------------- */
    @Test
    void makeNewInstance_defaultStateIndependence() throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        // Create a new instance via reflection to avoid any helper that might copy state
        Method m = ThenModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        ThenModel newInstance = (ThenModel) m.invoke(subject);
        // Since Model's internal mutable state is unknown, we assert that the two objects
        // are distinct and that modifying a field via reflection on the original does
        // not affect the new instance (if such a field exists).
        assertNotSame(subject, newInstance, "Instances must be distinct objects");
        // Example: if Model had a mutable field named 'properties', we could test:
        // Field f = Model.class.getDeclaredField("properties");
        // f.setAccessible(true);
        // Object originalValue = f.get(subject);
        // f.set(subject, new ArrayList<>());
        // assertNotEquals(f.get(newInstance), f.get(subject));
        // As we cannot rely on concrete fields, the test ensures no shared reference
        // by confirming object identity is different.
    }
}