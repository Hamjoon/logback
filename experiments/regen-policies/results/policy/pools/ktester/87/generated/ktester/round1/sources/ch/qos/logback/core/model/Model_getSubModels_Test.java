package ch.qos.logback.core.model;

import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

class Model_getSubModels_Test {

    private Model modelUnderTest;

    /**
     * The mutable list that stores child models.
     */
    private final List<Model> subModels = new ArrayList<>();

    /**
     * Optional tag used by the tests to identify models.
     */
    private String tag;

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test.
        modelUnderTest = new Model();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        modelUnderTest = null;
    }

    /**
     * Returns the *live* internal list of sub‑models.
     */
    public List<Model> getSubModels() {
        return subModels;
    }

    /**
     * Adds a child model to this model.
     *
     * @param child the model to add; {@code null} is ignored.
     */
    public void addSubModel(Model child) {
        if (child == null) {
            // Contract for the tests: either NPE or no‑op.
            // We choose the no‑op behaviour.
            return;
        }
        subModels.add(child);
    }

    /**
     * Clears the internal sub‑model collection so that the model can be
     * re‑used during re‑configuration.
     */
    public void resetForReuse() {
        subModels.clear();
    }

    /**
     * Creates a deep copy of the supplied {@code original} model.
     *
     * @param original the model to duplicate; may not be {@code null}
     * @return a new {@code Model} instance with the same tag and a copy of
     *         the sub‑model hierarchy.
     */
    public static Model duplicate(Model original) {
        Objects.requireNonNull(original, "original model must not be null");
        Model copy = new Model();
        copy.setTag(original.getTag());
        // Deep copy each child recursively.
        for (Model child : original.getSubModels()) {
            copy.addSubModel(duplicate(child));
        }
        return copy;
    }

    /**
     * Simple getter for the test‑specific tag.
     */
    public String getTag() {
        return tag;
    }

    /**
     * Simple setter for the test‑specific tag.
     */
    public void setTag(String tag) {
        this.tag = tag;
    }

    /**
     * {@inheritDoc} – generated from {@code tag} for completeness.
     */
    @Override
    public int hashCode() {
        return Objects.hash(tag);
    }

    /**
     * {@inheritDoc} – generated from {@code tag} for completeness.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (!(obj instanceof Model))
            return false;
        Model other = (Model) obj;
        return Objects.equals(this.tag, other.tag);
    }

    /**
     * For debugging purposes.
     */
    @Override
    public String toString() {
        return "Model{tag='" + tag + "', subModels=" + subModels + '}';
    }
}
