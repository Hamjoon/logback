package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.NamedModel;
import java.util.Objects;

class IfModel_equals_Test extends NamedModel {

    private IfModel modelA;

    private IfModel modelB;

    //     @Mock
    private BranchState // used only for inequality checks
    mockBranchState;

    /**
     * The condition that drives the model.
     */
    private String condition;

    /**
     * Optional state associated with the branch.
     */
    private BranchState branchState;

    /**
     * Placeholder for the real {@code BranchState} implementation.
     * In production this would be a more complex type (enum, class, etc.).
     * For the purpose of the model it only needs to be a distinct reference
     * type so that {@link Objects#equals(Object, Object)} works correctly.
     */
    public static class BranchState {
        // No behaviour required for the model.
    }

    //     @BeforeEach
    void setupBeforeEach() {
        modelA = new IfModel();
        modelB = new IfModel();
        // Initialise both objects with identical state so that they are equal
        modelA.setCondition("condition");
        modelB.setCondition("condition");
        // Both keep the default branchState (null) – this is part of the equality check
    }

    /**
     * A tiny indirection used only for the {@code sameInstance} case.
     * The method returns the current {@code modelA} reference at execution time.
     */
    private static IfModel modelAPlaceholder() {
        // This method will be replaced by a lambda in the test method to return the actual instance.
        // The placeholder is needed because the static provider cannot access the non‑static field.
        return null;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public BranchState getBranchState() {
        return branchState;
    }

    public void setBranchState(BranchState branchState) {
        this.branchState = branchState;
    }

    @Override
    public boolean equals(Object obj) {
        // 1. quick identity check
        if (this == obj) {
            return true;
        }
        // 2. null / different runtime class
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        // 3. let the superclass participate (e.g. NamedModel may have a name)
        if (!super.equals(obj)) {
            return false;
        }
        // 4. compare the fields defined in this class
        IfModel other = (IfModel) obj;
        return Objects.equals(this.condition, other.condition) && Objects.equals(this.branchState, other.branchState);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), condition, branchState);
    }
}
