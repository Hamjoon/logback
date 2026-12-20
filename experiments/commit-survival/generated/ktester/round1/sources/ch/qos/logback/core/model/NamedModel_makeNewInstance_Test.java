package ch.qos.logback.core.model;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class NamedModel_makeNewInstance_Test implements Model, INamedModel {

    /**
     * The instance on which the protected method will be called.
     */
    private NamedModel original;

    /**
     * Unique identifier generator – guarantees that every instance gets a distinct {@code id}.
     */
    private static final AtomicLong ID_GENERATOR = new AtomicLong();

    /**
     * The unique identifier of this instance.
     */
    private final long id = ID_GENERATOR.incrementAndGet();

    /**
     * Optional name – may be {@code null}.
     */
    private String name;

    /**
     * Additional fields that are not relevant for the current tests but are kept to mimic the
     * original class signature.
     */
    private String tag;

    private String bodyText;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        original = new NamedModel();
        // Give it a distinct state to ensure the new instance does not copy it.
        original.setName("original-name");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary but keeps pattern consistent.
        original = null;
    }

    /**
     * Provides name strings for the {@link #makeNewInstance_noExceptionOnVariousStates(String)} test.
     * Includes an empty string and a very long string (10,000 characters).
     */
    private static Stream<String> nameVariationsProvider() {
        String empty = "";
        StringBuilder longBuilder = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            longBuilder.append('a');
        }
        String longString = longBuilder.toString();
        return Stream.of(empty, longString);
    }

    /**
     * Creates a brand‑new {@link NamedModel} instance.
     *
     * <p>The method does **not** copy any mutable state (such as {@code name},
     * {@code tag} or {@code bodyText}) from the current object.  It simply returns a
     * fresh instance with its own unique identifier.
     *
     * @return a newly created {@code NamedModel}
     */
    protected NamedModel makeNewInstance() {
        return new NamedModel();
    }

    /* --------------------------------------------------------------------- */
    /* Accessor methods – not used by the tests but kept for completeness. */
    /* --------------------------------------------------------------------- */

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public String getBodyText() {
        return bodyText;
    }

    public void setBodyText(String bodyText) {
        this.bodyText = bodyText;
    }

    public long getId() {
        return id;
    }

    /* --------------------------------------------------------------------- */
    /* Test cases */
    /* --------------------------------------------------------------------- */

    @Test
    void makeNewInstance_returnsNewNamedModelInstance() {
        // when
        NamedModel newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(NamedModel.class, newInstance, "makeNewInstance() should return an instance of NamedModel");
        assertNotSame(original, newInstance, "makeNewInstance() should return a different object than the original");
    }

    @Test
    void makeNewInstance_hasDefaultState() {
        // when
        NamedModel newInstance = original.makeNewInstance();
        // then
        assertNull(newInstance.getName(), "A freshly created NamedModel should have a null name by default");
    }

    @Test
    void makeNewInstance_doesNotShareMutableState() {
        // when
        NamedModel newInstance = original.makeNewInstance();
        // then
        original.setName("changed-name");
        assertEquals("changed-name", original.getName(), "Original instance should reflect the change");
        assertNull(newInstance.getName(), "New instance should remain unaffected by changes to the original");
    }

    @Test
    void makeNewInstance_respectsTypeHierarchy() {
        NamedModel newInstance = original.makeNewInstance();
        assertTrue(newInstance instanceof Model, "Returned instance should be a subclass of Model");
        assertTrue(newInstance instanceof INamedModel, "Returned instance should implement INamedModel");
    }

    @Test
    void makeNewInstance_equalsBehavior() {
        NamedModel newInstance = original.makeNewInstance();
        NamedModel anotherInstance = original.makeNewInstance();
        assertNotEquals(original, newInstance, "Original and new instance must not be equal");
        assertNotEquals(newInstance, anotherInstance, "Two separate new instances must not be equal");
    }

    @Test
    void makeNewInstance_hashCodeDifferenceFromOriginal() {
        NamedModel newInstance = original.makeNewInstance();
        assertNotEquals(original.hashCode(), newInstance.hashCode(),
                "Hash code of new instance should differ from original's hash code");
    }

    @Test
    void makeNewInstance_hashCodeStabilityWithinInstance() {
        NamedModel newInstance = original.makeNewInstance();
        int firstHash = newInstance.hashCode();
        int secondHash = newInstance.hashCode();
        assertEquals(firstHash, secondHash, "Calling hashCode() repeatedly on the same instance must return the same value");
    }

    @Test
    void makeNewInstance_equalsSelfConsistency() {
        NamedModel newInstance = original.makeNewInstance();
        assertTrue(newInstance.equals(newInstance), "An instance must be equal to itself");
    }

    @Test
    void makeNewInstance_nameIsolation_originalHasNonNullName() {
        original.setName("alpha");
        NamedModel newInstance = original.makeNewInstance();
        assertNull(newInstance.getName(), "New instance should have a null name even when original's name is non‑null");
        assertEquals("alpha", original.getName(), "Original's name must remain unchanged after makeNewInstance()");
    }

    @Test
    void makeNewInstance_nameIsolation_originalNameIsNull() {
        original.setName(null);
        NamedModel newInstance = original.makeNewInstance();
        assertNull(newInstance.getName(), "New instance should have a null name when original's name is null");
        assertNull(original.getName(), "Original's name should still be null");
    }

    @Test
    void makeNewInstance_multipleCallsDistinctReferences() {
        NamedModel first = original.makeNewInstance();
        NamedModel second = original.makeNewInstance();
        assertNotSame(first, second, "Two calls to makeNewInstance() must return different object references");
        assertNotEquals(first, second, "Two distinct new instances must not be equal according to equals()");
    }

    @ParameterizedTest
    @MethodSource("nameVariationsProvider")
    void makeNewInstance_noExceptionOnVariousStates(String nameToSet) {
        original.setName(nameToSet);
        assertDoesNotThrow(() -> {
            NamedModel newInstance = original.makeNewInstance();
            assertNotNull(newInstance);
        }, "makeNewInstance() should not throw an exception for name = \"" + nameToSet + "\"");
    }

    /* --------------------------------------------------------------------- */
    /* Implementation of INamedModel (required by the class declaration)    */
    /* --------------------------------------------------------------------- */

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    /* --------------------------------------------------------------------- */
    /* Equality, hashCode and toString – based on the unique identifier.    */
    /* --------------------------------------------------------------------- */

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (o == null || getClass() != o.getClass())
//             return false;
//         NamedModel that = (NamedModel) o;
//         return id == that.id;
//     }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "NamedModel [tag=" + tag + ", bodyText=" + bodyText + ", id=" + id + "]";
    }
}