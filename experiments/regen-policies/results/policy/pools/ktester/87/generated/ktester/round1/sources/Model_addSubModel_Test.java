package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class Model_addSubModel_Test {

    /**
     * Parent model used in the tests.
     */
    private Model parent;

    /**
     * First child model.
     */
    private Model child1;

    /**
     * Second child model.
     */
    private Model child2;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances before each test to guarantee isolation.
        parent = new Model();
        child1 = new Model();
        child2 = new Model();
        // Give the models identifiable data – this is optional but helps debugging.
        parent.setTag("parent");
        child1.setTag("child1");
        child2.setTag("child2");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references (not strictly necessary, but keeps the pattern clear).
        parent = null;
        child1 = null;
        child2 = null;
    }

    /**
     * Supplies edge‑case arguments for the {@link #parameterizedAddSubModelEdgeCases(Model, String)} test.
     *
     * @return a stream of {@link Model} instances together with a short description.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideAddSubModelEdgeCases() {
        Model nullModel = null;
        // Same instance (will be added twice inside the test)
        Model sameInstance = new Model();
        sameInstance.setTag("duplicate");
        sameInstance.setLineNumber(1);
        // Populated model with non‑default fields
        Model populated = new Model();
        populated.setTag("populatedTag");
        populated.setLineNumber(99);
        // Assuming addText is public; if not, reflection would be required.
        populated.addText("populated body");
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(nullModel, "null argument"), org.junit.jupiter.params.provider.Arguments.of(sameInstance, "same instance added twice"), org.junit.jupiter.params.provider.Arguments.of(populated, "model with populated fields"));
    }

    @Test
    @DisplayName("addSubModel adds a single child to the parent")
    void testAddSingleSubModel() {
        // Given: a parent model with no sub‑models
        assertTrue(parent.getSubModels().isEmpty(), "Parent should start with an empty sub‑model list");
        // When: adding a child model
        parent.addSubModel(child1);
        // Then: the sub‑model list contains exactly that child
        List<Model> subModels = parent.getSubModels();
        assertEquals(1, subModels.size(), "Parent should contain exactly one sub‑model");
        assertSame(child1, subModels.get(0), "The stored sub‑model should be the same instance that was added");
    }

    @Test
    @DisplayName("addSubModel preserves insertion order for multiple children")
    void testAddMultipleSubModelsPreserveOrder() {
        // When: adding two children sequentially
        parent.addSubModel(child1);
        parent.addSubModel(child2);
        // Then: both children are present in the order they were added
        List<Model> subModels = parent.getSubModels();
        assertEquals(2, subModels.size(), "Parent should contain two sub‑models");
        assertSame(child1, subModels.get(0), "First added child should be at index 0");
        assertSame(child2, subModels.get(1), "Second added child should be at index 1");
    }

    @Test
    @DisplayName("addSubModel stores a reference, not a copy")
    void testAddSubModelStoresReference() {
        // When: adding a child and then mutating the child
        parent.addSubModel(child1);
        child1.setTag("modifiedTag");
        // Then: the modification is visible through the parent's sub‑model list
        Model retrieved = parent.getSubModels().get(0);
        assertEquals("modifiedTag", retrieved.getTag(), "The parent should hold a reference to the original child, reflecting its state changes");
    }

    @Test
    @DisplayName("addSubModel allows adding null without throwing")
    void testAddNullSubModel() {
        // When: adding a null reference
        parent.addSubModel(null);
        // Then: the list contains a single null entry
        List<Model> subModels = parent.getSubModels();
        assertEquals(1, subModels.size(), "Parent should contain one entry even if it is null");
        assertNull(subModels.get(0), "The stored entry should be null");
    }

    @Test
    @DisplayName("addSubModel allows adding the same instance multiple times")
    void testAddSameModelMultipleTimes() {
        // Given: the same child instance
        Model same = child1;
        // When: adding the same instance twice
        parent.addSubModel(same);
        parent.addSubModel(same);
        // Then: the list size reflects both additions and both entries refer to the same object
        List<Model> subModels = parent.getSubModels();
        assertEquals(2, subModels.size(), "Adding the same model twice should increase the list size by two");
        assertSame(same, subModels.get(0), "First entry should be the original instance");
        assertSame(same, subModels.get(1), "Second entry should also be the original instance");
    }

    @Test
    @DisplayName("addSubModel does not modify a populated model's state")
    void testAddModelWithPopulatedFields() {
        // Given: a model with non‑default fields
        Model populated = new Model();
        populated.setTag("populatedTag");
        populated.setLineNumber(42);
        // Assuming addText exists and works – we use reflection only if the method is not public.
        // The API declares `public void addText(String)`, so we can call it directly.
        populated.addText("some body text");
        // Capture the state before addition
        String originalTag = populated.getTag();
        int originalLine = populated.getLineNumber();
        String originalBody = populated.getBodyText();
        // When: adding the populated model as a sub‑model
        parent.addSubModel(populated);
        // Then: the added model's fields remain unchanged
        assertEquals(originalTag, populated.getTag(), "Tag should remain unchanged after being added as a sub‑model");
        assertEquals(originalLine, populated.getLineNumber(), "Line number should remain unchanged after being added as a sub‑model");
        assertEquals(originalBody, populated.getBodyText(), "Body text should remain unchanged after being added as a sub‑model");
        // Also verify that the parent holds the same reference
        Model retrieved = parent.getSubModels().get(0);
        assertSame(populated, retrieved, "Parent should store the exact instance that was added");
    }

    @ParameterizedTest(name = "{index} => m={0}")
    @MethodSource("provideAddSubModelEdgeCases")
    @DisplayName("addSubModel edge‑case parameterized test")
    void parameterizedAddSubModelEdgeCases(Model m, String description) {
        // When: adding the supplied model (which may be null or a duplicate)
        parent.addSubModel(m);
        // For duplicate case we add a second time inside the stream provider if needed.
        // The assertions are specific to each case and are performed here.
        if (m == null) {
            List<Model> subModels = parent.getSubModels();
            assertEquals(1, subModels.size(), "When null is added, list size should be 1");
            assertNull(subModels.get(0), "The stored entry should be null");
        } else if (m == child1) {
            // duplicate addition scenario: we add the same instance twice
            parent.addSubModel(m);
            List<Model> subModels = parent.getSubModels();
            assertEquals(2, subModels.size(), "Adding the same instance twice should result in size 2");
            assertSame(child1, subModels.get(0));
            assertSame(child1, subModels.get(1));
        } else {
            // populated model scenario
            List<Model> subModels = parent.getSubModels();
            assertEquals(1, subModels.size(), "List should contain exactly the populated model");
            Model retrieved = subModels.get(0);
            assertSame(m, retrieved, "Parent should store the exact instance that was added");
            // Verify that its state hasn't been altered by the add operation
            assertEquals(m.getTag(), retrieved.getTag());
            assertEquals(m.getLineNumber(), retrieved.getLineNumber());
            assertEquals(m.getBodyText(), retrieved.getBodyText());
        }
    }
}
