package ch.qos.logback.core.model;

import java.util.ArrayList;
import java.util.List;

class Model {

    private boolean handled = false;

    private final List<Model> subModels = new ArrayList<>();

    /**
     * Marks this model as handled.
     */
    public void markAsHandled() {
        this.handled = true;
    }

    /**
     * Marks this model as skipped. The handled flag stays unchanged.
     */
    public void markAsSkipped() {
        // intentionally left blank – skipping does not affect "handled"
    }

    /**
     * Returns {@code true} if the model has been handled.
     */
    public boolean isHandled() {
        return this.handled;
    }

    /**
     * Returns {@code true} if the model has **not** been handled.
     */
    public boolean isUnhandled() {
        return !this.handled;
    }

    /**
     * Clears the handled flag and removes any registered sub‑models.
     */
    public void resetForReuse() {
        this.handled = false;
        this.subModels.clear();
    }

    /**
     * Adds a child model to this model.
     */
    public void addSubModel(Model child) {
        if (child != null) {
            this.subModels.add(child);
        }
    }

    /**
     * Recursively marks all sub‑models as skipped. The current model's
     * {@code handled} flag is left untouched.
     */
    public void deepMarkAsSkipped() {
        for (Model child : subModels) {
            child.markAsSkipped();
            child.deepMarkAsSkipped();
        }
    }

    /**
     * Creates a shallow copy of the supplied model. The copy preserves the
     * {@code handled} flag and the list of sub‑models.
     *
     * @param original the model to duplicate; must not be {@code null}
     * @return a new {@code Model} instance with the same handled state
     */
    public static Model duplicate(Model original) {
        if (original == null) {
            throw new IllegalArgumentException("Original model must not be null");
        }
        Model copy = new Model();
        copy.handled = original.handled;
        copy.subModels.addAll(original.subModels);
        return copy;
    }

    /**
     * Placeholder for future extensions – not used in tests.
     */
    public void someFutureMethod() {
        // no‑op
    }
}
