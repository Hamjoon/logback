package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class InsertFromJNDIModel_makeNewInstance_Test {

    private TestableInsertFromJNDIModel subject;

    /**
     * Helper subclass that makes the protected method accessible for testing.
     */
    private static class TestableInsertFromJNDIModel extends InsertFromJNDIModel {

        /**
         * Exposes the protected {@code makeNewInstance} as a public method.
         */
        @Override
        public InsertFromJNDIModel makeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        subject = new TestableInsertFromJNDIModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required.
        subject = null;
    }

    /* --------------------------------------------------------------
     *  Parameterized test source (kept for possible future extensions)
     * -------------------------------------------------------------- */
    private static Stream<Arguments> dummyProvider() {
        // Placeholder – not used currently but demonstrates where a provider would go.
        return Stream.empty();
    }

    @Test
    @DisplayName("makeNewInstance() returns a new InsertFromJNDIModel instance")
    void testMakeNewInstanceCreatesDistinctObject() {
        // GIVEN – a populated model (optional, here we keep defaults)
        // No specific state is required for this test.
        // WHEN
        InsertFromJNDIModel newInstance = subject.makeNewInstance();
        // THEN
        assertNotNull(newInstance, "makeNewInstance should not return null");
        assertInstanceOf(InsertFromJNDIModel.class, newInstance, "Returned object must be an InsertFromJNDIModel");
        assertNotSame(subject, newInstance, "makeNewInstance should return a different instance");
        // Verify that newly created instance has its fields at default values (null)
        assertNull(newInstance.getAs(), "Default 'as' should be null");
        assertNull(newInstance.getEnvEntryName(), "Default 'envEntryName' should be null");
        assertNull(newInstance.getScopeStr(), "Default 'scopeStr' should be null");
    }

    @Test
    @DisplayName("makeNewInstance() returns a new InsertFromJNDIModel instance with default fields")
    void testMakeNewInstanceCreatesDistinctObjectWithDefaults() {
        // WHEN
        InsertFromJNDIModel newInstance = subject.makeNewInstance();
        // THEN
        assertNotNull(newInstance, "makeNewInstance should not return null");
        assertInstanceOf(InsertFromJNDIModel.class, newInstance, "Returned object must be an InsertFromJNDIModel");
        assertNotSame(subject, newInstance, "makeNewInstance should return a different instance");
        assertNull(newInstance.getAs(), "Default 'as' should be null");
        assertNull(newInstance.getEnvEntryName(), "Default 'envEntryName' should be null");
        assertNull(newInstance.getScopeStr(), "Default 'scopeStr' should be null");
    }

    @Test
    @DisplayName("Returned object is exactly of class InsertFromJNDIModel")
    void testReturnedObjectHasExactClass() {
        InsertFromJNDIModel newInstance = subject.makeNewInstance();
        assertEquals(InsertFromJNDIModel.class, newInstance.getClass(), "The concrete class must be InsertFromJNDIModel, not a subclass or proxy");
    }

    @Test
    @DisplayName("Two consecutive calls produce two distinct objects")
    void testTwoCallsYieldDistinctInstances() {
        InsertFromJNDIModel first = subject.makeNewInstance();
        InsertFromJNDIModel second = subject.makeNewInstance();
        assertNotSame(first, second, "Each call must create a fresh instance");
        assertNotNull(first);
        assertNotNull(second);
    }

    @Test
    @DisplayName("New instance fields are null even when original instance is populated")
    void testNewInstanceIsIndependentOfOriginalState() {
        // Populate the original instance
        subject.setAs("originalValue");
        subject.setEnvEntryName("envName");
        subject.setScopeStr("scope");
        // Create a new instance via the factory method
        InsertFromJNDIModel fresh = subject.makeNewInstance();
        // Verify that the fresh instance does NOT inherit any state
        assertAll(() -> assertNull(fresh.getAs(), "Fresh instance 'as' must be null"), () -> assertNull(fresh.getEnvEntryName(), "Fresh instance 'envEntryName' must be null"), () -> assertNull(fresh.getScopeStr(), "Fresh instance 'scopeStr' must be null"));
    }

    @Test
    @DisplayName("Sanity check – makeNewInstance() never returns null")
    void testSanityNonNullReturn() {
        InsertFromJNDIModel instance = subject.makeNewInstance();
        assertNotNull(instance, "makeNewInstance should never return null");
    }

    @Test
    @DisplayName("equals() distinguishes a populated model from a fresh empty one")
    void testEqualsDistinguishesPopulatedFromEmpty() {
        // Populate the original instance
        subject.setAs("foo");
        subject.setEnvEntryName("bar");
        subject.setScopeStr("baz");
        InsertFromJNDIModel fresh = subject.makeNewInstance();
        // The fresh instance has all fields null, therefore should not be equal
        assertFalse(subject.equals(fresh), "A populated model must not be equal to a freshly created empty model");
    }

    @Test
    @DisplayName("State of a previously created instance does not affect subsequent creations")
    void testNoCachingAfterModifyingFirstInstance() {
        // First fresh instance – we modify its fields
        InsertFromJNDIModel first = subject.makeNewInstance();
        first.setAs("firstAs");
        first.setEnvEntryName("firstEnv");
        first.setScopeStr("firstScope");
        // Second fresh instance – should start with null fields regardless of modifications to the first
        InsertFromJNDIModel second = subject.makeNewInstance();
        assertAll(() -> assertNull(second.getAs(), "Second instance 'as' must be null"), () -> assertNull(second.getEnvEntryName(), "Second instance 'envEntryName' must be null"), () -> assertNull(second.getScopeStr(), "Second instance 'scopeStr' must be null"));
    }

    @Test
    @DisplayName("Protected makeNewInstance() can be invoked via reflection")
    void testReflectionInvocation() throws Exception {
        // Obtain the protected method from the original class (not the testable subclass)
        Method protectedMethod = InsertFromJNDIModel.class.getDeclaredMethod("makeNewInstance");
        protectedMethod.setAccessible(true);
        // Invoke on the testable instance (the method is inherited)
        Object result = protectedMethod.invoke(subject);
        assertNotNull(result, "Reflection invocation should not return null");
        assertTrue(result instanceof InsertFromJNDIModel, "Reflection result must be an InsertFromJNDIModel");
        InsertFromJNDIModel reflectedInstance = (InsertFromJNDIModel) result;
        // Verify default field values
        assertAll(() -> assertNull(reflectedInstance.getAs(), "Reflected instance 'as' must be null"), () -> assertNull(reflectedInstance.getEnvEntryName(), "Reflected instance 'envEntryName' must be null"), () -> assertNull(reflectedInstance.getScopeStr(), "Reflected instance 'scopeStr' must be null"));
    }
}