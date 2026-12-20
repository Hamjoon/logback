package ch.qos.logback.core.model;

import java.util.List;
import java.util.ArrayList;
import java.util.Objects;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.mockito.junit.jupiter.MockitoExtension;
// Static import of JUnit assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Model_getSubModels_Test {

    /**
     * The model under test.
     */
    private Model model;

    /**
     * Helper sub‑models used in the tests.
     */
    private Model child1;

    private Model child2;

    /**
     * Optional tag used by the tests.
     */
    private String tag;

    /**
     * The mutable list that stores child models.
     */
    private List<Model> subModels = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance for each test.
        model = new Model();
        // Create a couple of child models that can be added to the parent.
        child1 = new Model();
        child1.setTag("child1");
        child2 = new Model();
        child2.setTag("child2");
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental cross‑test contamination.
        model = null;
        child1 = null;
        child2 = null;
    }

    /**
     * Returns the tag associated with this model.
     */
    public String getTag() {
        return tag;
    }

    /**
     * Sets the tag for this model.
     */
    public void setTag(String tag) {
        this.tag = tag;
    }

    /**
     * Returns the live list of sub‑models. The returned list is mutable and any
     * modifications (add, remove, clear, etc.) directly affect this model's
     * internal state.
     *
     * @return the internal list of sub‑models (never {@code null})
     */
    public List<Model> getSubModels() {
        return subModels;
    }

    /**
     * Adds a sub‑model to this model.
     *
     * @param subModel the model to add; must not be {@code null}
     * @throws NullPointerException if {@code subModel} is {@code null}
     */
    public void addSubModel(Model subModel) {
        if (subModel == null) {
            throw new NullPointerException("subModel cannot be null");
        }
        subModels.add(subModel);
    }

    /**
     * Clears the internal state so that the instance can be reused.
     */
    public void resetForReuse() {
        subModels.clear();
        tag = null;
    }

    /**
     * Creates a shallow duplicate of the supplied model. The new instance has
     * the same tag and a copy of the sub‑model list (the sub‑models themselves
     * are not cloned).
     *
     * @param original the model to duplicate; may be {@code null}
     * @return a new {@code Model} instance or {@code null} if {@code original}
     *         is {@code null}
     */
    public static Model duplicate(Model original) {
        if (original == null) {
            return null;
        }
        Model copy = new Model();
        copy.tag = original.tag;
        copy.subModels = new ArrayList<>(original.subModels);
        return copy;
    }

    @Test
    @DisplayName("getSubModels() returns an empty list for a newly created Model")
    void returnsEmptyListWhenNoSubModelsAdded() {
        // Given – a freshly created Model (setupBeforeEach already did this)
        // When
        List<Model> subModels = model.getSubModels();
        // Then
        assertNotNull(subModels, "The returned list should never be null");
        assertTrue(subModels.isEmpty(), "A new Model should have no sub‑models");
    }

    @Test
    @DisplayName("Adding sub‑models via addSubModel() is reflected by getSubModels()")
    void addedSubModelsAreVisibleThroughGetter() {
        // Given
        // (model, child1, child2 are already instantiated)
        // When
        model.addSubModel(child1);
        model.addSubModel(child2);
        List<Model> subModels = model.getSubModels();
        // Then
        assertEquals(2, subModels.size(), "Two sub‑models should be present");
        assertTrue(subModels.contains(child1), "First child should be present");
        assertTrue(subModels.contains(child2), "Second child should be present");
    }

    @Test
    @DisplayName("The list returned by getSubModels() is mutable and affects the Model")
    void returnedListIsLiveAndModifiable() {
        // Given
        List<Model> subModels = model.getSubModels();
        assertTrue(subModels.isEmpty(), "Pre‑condition: list should start empty");
        // When – modify the list directly
        subModels.add(child1);
        subModels.add(child2);
        // Then – the Model's internal state must reflect the modifications
        List<Model> afterModification = model.getSubModels();
        assertEquals(2, afterModification.size(), "Modifications to the returned list must be reflected in the Model");
        assertSame(child1, afterModification.get(0));
        assertSame(child2, afterModification.get(1));
    }

    @Test
    @DisplayName("Clearing the list returned by getSubModels() clears the Model's sub‑models")
    void clearingReturnedListClearsModelState() {
        // Given
        model.addSubModel(child1);
        model.addSubModel(child2);
        assertEquals(2, model.getSubModels().size(), "Pre‑condition: Model should contain two sub‑models");
        // When
        model.getSubModels().clear();
        // Then
        assertTrue(model.getSubModels().isEmpty(), "Clearing the list should also clear the Model's internal collection");
    }

    @Test
    @DisplayName("Adding a single sub‑model is reflected by getSubModels()")
    void singleSubModelIsVisibleThroughGetter() {
        // When
        model.addSubModel(child1);
        List<Model> subModels = model.getSubModels();
        // Then
        assertEquals(1, subModels.size(), "Exactly one sub‑model should be present");
        assertSame(child1, subModels.get(0), "The stored sub‑model must be the one that was added");
    }

    @Test
    @DisplayName("Adding sub‑models via addSubModel() preserves insertion order")
    void addedSubModelsAreVisibleThroughGetterInOrder() {
        // When
        model.addSubModel(child1);
        model.addSubModel(child2);
        List<Model> subModels = model.getSubModels();
        // Then
        assertEquals(2, subModels.size(), "Two sub‑models should be present");
        assertSame(child1, subModels.get(0), "First added child should be at index 0");
        assertSame(child2, subModels.get(1), "Second added child should be at index 1");
    }

    @Test
    @DisplayName("addSubModel(null) throws NullPointerException")
    void addingNullSubModelThrowsNPE() {
        // When / Then
        assertThrows(NullPointerException.class, () -> model.addSubModel(null), "Adding a null sub‑model should result in NullPointerException");
    }

    @Override
    public int hashCode() {
        return Objects.hash(tag, subModels);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || !(obj instanceof Model)) {
            return false;
        }
        Model other = (Model) obj;
        return Objects.equals(tag, other.tag) && Objects.equals(subModels, other.subModels);
    }
}
