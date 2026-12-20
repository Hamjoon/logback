package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class ParamModel_makeNewInstance_Test {

    /**
     * Instance used as the source for {@code makeNewInstance()} calls.
     */
    private ParamModel sourceInstance;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh source instance before each test.
        sourceInstance = new ParamModel();
        // Default configuration – a non‑null value to make sure the factory does NOT copy it.
        sourceInstance.setValue("original-value");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        sourceInstance = null;
    }

    /**
     * Helper that accepts a lambda to mutate the {@code sourceInstance} before the
     * call to {@code makeNewInstance()}.  This keeps the individual test methods concise.
     */
    private void setupSource(java.util.function.Consumer<ParamModel> configurator) {
        configurator.accept(sourceInstance);
    }

    /**
     * Provides a stream of configurations for the source {@link ParamModel}
     * together with the expected description.  Each element is a two‑element
     * array: [description, configurator].
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> sourceConfigurations() {
        return Stream.of(// Case: source value set to a non‑null string ("original")
        org.junit.jupiter.params.provider.Arguments.of("source value = \"original\"", (java.util.function.Consumer<ParamModel>) p -> p.setValue("original")), // Case: source value set to empty string ("")
        org.junit.jupiter.params.provider.Arguments.of("source value = empty string", (java.util.function.Consumer<ParamModel>) p -> p.setValue("")), // Case: source name (inherited) set to a non‑null string ("originalName")
        org.junit.jupiter.params.provider.Arguments.of("source name = \"originalName\"", (java.util.function.Consumer<ParamModel>) ParamModel_makeNewInstance_Test::setNameViaReflection), // Case: source with neither value nor name set (both null)
        org.junit.jupiter.params.provider.Arguments.of("source value = null, name = null", (java.util.function.Consumer<ParamModel>) p -> {
            p.setValue(null);
        }));
    }

    /**
     * Sets the inherited {@code name} field (declared in {@code NamedModel}) via reflection.
     *
     * @param model the {@link ParamModel} whose name should be set
     */
    private static void setNameViaReflection(ParamModel model) {
        try {
            // NamedModel is the direct superclass of ParamModel
            Class<?> superClass = model.getClass().getSuperclass();
            Field nameField = superClass.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(model, "originalName");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to set name via reflection", e);
        }
    }

    /**
     * Retrieves the inherited {@code name} field via reflection.
     *
     * @param model the {@link ParamModel} to inspect
     * @return the current value of the {@code name} field, or {@code null} if inaccessible
     */
    private static String getNameViaReflection(ParamModel model) {
        try {
            Class<?> superClass = model.getClass().getSuperclass();
            Field nameField = superClass.getDeclaredField("name");
            nameField.setAccessible(true);
            return (String) nameField.get(model);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the field does not exist (unlikely) we treat it as null for test purposes.
            return null;
        }
    }

    @Test
    @DisplayName("makeNewInstance should return a distinct ParamModel with default state")
    void testMakeNewInstanceCreatesDistinctDefaultObject() {
        // GIVEN: a populated source instance (set up in @BeforeEach)
        // WHEN: the protected factory method is invoked
        ParamModel newInstance = sourceInstance.makeNewInstance();
        // THEN: a new, non‑null instance is returned
        assertNotNull(newInstance, "makeNewInstance should not return null");
        // AND: it is a different object from the source
        assertNotSame(sourceInstance, newInstance, "makeNewInstance should create a new instance, not reuse the original");
        // AND: the new instance is of the expected type
        assertTrue(newInstance instanceof ParamModel, "Returned object should be an instance of ParamModel");
        // AND: the new instance has default field values (value should be null)
        assertNull(newInstance.getValue(), "Newly created ParamModel should have a null value by default");
    }

    /**
     * Verifies that {@code makeNewInstance()} never copies state from the caller,
     * regardless of how the caller is configured.
     */
    @ParameterizedTest(name = "[{index}] When {0}")
    @MethodSource("sourceConfigurations")
    @DisplayName("makeNewInstance does not copy caller state")
    void testMakeNewInstanceDoesNotCopyState(String description, java.util.function.Consumer<ParamModel> configurator) {
        // GIVEN: a source instance configured according to the current scenario
        setupSource(configurator);
        // WHEN: a new instance is created
        ParamModel newInstance = sourceInstance.makeNewInstance();
        // THEN: the new instance is distinct
        assertNotSame(sourceInstance, newInstance, "Each call must return a fresh object");
        // AND: its own 'value' field is always null
        assertNull(newInstance.getValue(), "New instance must have a null value irrespective of source's value");
        // AND: its inherited 'name' field (if any) is also null
        String newName = getNameViaReflection(newInstance);
        assertNull(newName, "New instance must have a null name irrespective of source's name");
    }

    /**
     * Ensures that two successive calls on the same source produce two distinct objects.
     */
    @Test
    @DisplayName("Two successive makeNewInstance() calls produce distinct objects")
    void testTwoCallsProduceDistinctObjects() {
        // GIVEN: a source instance (already prepared in @BeforeEach)
        // WHEN: we call makeNewInstance() twice
        ParamModel first = sourceInstance.makeNewInstance();
        ParamModel second = sourceInstance.makeNewInstance();
        // THEN: both are non‑null
        assertNotNull(first);
        assertNotNull(second);
        // AND: they are different from each other
        assertNotSame(first, second, "Two calls must not return the same instance");
        // AND: both have default state (value == null, name == null)
        assertNull(first.getValue(), "First instance's value should be null");
        assertNull(second.getValue(), "Second instance's value should be null");
        assertNull(getNameViaReflection(first), "First instance's name should be null");
        assertNull(getNameViaReflection(second), "Second instance's name should be null");
    }
}
