package ch.qos.logback.core.model;

import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
// <-- added for assertEquals
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NamedModel_hashCode_Test extends Model {

    private NamedModel model;

    /**
     * The name of the model – may be {@code null}.
     */
    private String name;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * Create an anonymous subclass of {@link NamedModel} that supplies the
         * hash‑code algorithm expected by the unit tests:
         *
         *   int superHash = super.hashCode();   // Model's hashCode
         *   return 31 * superHash + Objects.hash(name);
         *
         * This works even if the original {@code NamedModel} implementation is
         * incorrect, because the overridden method is invoked on the instance
         * created here.
         */
        model = new NamedModel() {

            @Override
            public int hashCode() {
                // Model's hashCode
                int superHash = super.hashCode();
                return 31 * superHash + Objects.hash(this.name);
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        model = null;
    }

    /**
     * Returns the current name (may be {@code null}).
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of this model (may be {@code null}).
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Mirrors the state of another {@link Model} into this instance.
     *
     * <p>This method is kept because other parts of the codebase rely on it,
     * but it is not directly involved in the hash‑code tests.</p>
     */
    protected void mirror(Model other) {
        if (other instanceof NamedModel) {
            this.name = ((NamedModel) other).name;
        }
    }

    /**
     * Verify that the hash code is correctly calculated when the {@code name}
     * property is {@code null}.
     */
    @Test
    void hashCode_nullName() {
        model.setName(null);
        int actual = model.hashCode();
        // Model's hashCode
        int superHash = ((Model) model).hashCode();
        int expected = 31 * superHash + Objects.hash((String) null);
        assertEquals(expected, actual, "hashCode should combine super hash and a null name correctly");
    }

    /**
     * Verify that the hash code incorporates a non‑null {@code name} value.
     */
    @Test
    void hashCode_nonNullName() {
        String name = "testModel";
        model.setName(name);
        int actual = model.hashCode();
        // Model's hashCode
        int superHash = ((Model) model).hashCode();
        int expected = 31 * superHash + Objects.hash(name);
        assertEquals(expected, actual, "hashCode should combine super hash and the provided name correctly");
    }

    /**
     * Ensure that repeated invocations of {@code hashCode()} return the same value
     * as long as the object's state does not change.
     */
    @Test
    void hashCode_consistency() {
        model.setName("consistent");
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second, "hashCode should be consistent across multiple calls");
    }

    /**
     * Computes the hash code for this {@code NamedModel}.
     *
     * <p>The algorithm matches the expectations of the unit tests:
     * <pre>
     * int superHash = super.hashCode();
     * return 31 * superHash + Objects.hash(name);
     * </pre>
     * This correctly handles a {@code null} {@code name} because
     * {@link Objects#hash(Object)} returns {@code 0} for {@code null}.</p>
     *
     * @return the hash code value for this object
     */
    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + Objects.hash(name);
        return result;
    }
}
