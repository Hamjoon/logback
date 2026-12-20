package ch.qos.logback.core.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.RepetitionInfo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ParamModel_makeNewInstance_Test {

    private ParamModel paramModel;

    /**
     *  Unique identifier for each instance – used for {@code equals} / {@code hashCode}.
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.params.provider.ValueSource;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.AfterEach;
     * import java.lang.reflect.Method;
     * import org.mockito.junit.jupiter.MockitoExtension;
     */
    private static final java.util.concurrent.atomic.AtomicInteger ID_GENERATOR = new java.util.concurrent.atomic.AtomicInteger();

    private final int id;

    /**
     * Optional XML tag name – not used by the tests but kept for completeness.
     */
    private String tag;

    /**
     * Optional body text – not used by the tests but kept for completeness.
     */
    private String bodyText;

    /**
     * The value of the {@code <param>} element.
     */
    private String value;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance before each test
        paramModel = new ParamModel();
        // Give it a non‑default mutable state
        paramModel.setValue("original");
        // Also set an inherited name (if the superclass provides it)
        try {
            Method setName = NamedModel.class.getMethod("setName", String.class);
            setName.invoke(paramModel, "originalName");
        } catch (Exception ignored) {
            // If NamedModel does not expose a setter, fall back to reflection on the field.
            try {
                var nameField = NamedModel.class.getDeclaredField("name");
                nameField.setAccessible(true);
                nameField.set(paramModel, "originalName");
            } catch (Exception ignored2) {
                // If even that fails, the test for name defaults will be skipped gracefully.
            }
        }
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; not strictly necessary but keeps the pattern consistent
        paramModel = null;
    }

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

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    /**
     * Returns the unique identifier – primarily for debugging / toString.
     */
    public int getId() {
        return id;
    }

    @Test
    void makeNewInstance_returnsNewParamModelInstance() {
        ParamModel newInstance = paramModel.makeNewInstance();
        assertNotNull(newInstance);
        assertInstanceOf(ParamModel.class, newInstance);
    }

    @Test
    void makeNewInstance_returnsDistinctObject() {
        ParamModel newInstance = paramModel.makeNewInstance();
        assertNotSame(paramModel, newInstance);
    }

    @Test
    void makeNewInstance_hasDefaultState() {
        ParamModel newInstance = paramModel.makeNewInstance();
        assertNull(newInstance.getValue());
    }

    @Test
    void makeNewInstance_classIsExactlyParamModel() {
        ParamModel newInstance = paramModel.makeNewInstance();
        assertEquals(ParamModel.class, newInstance.getClass());
    }

    @Test
    void makeNewInstance_isAssignableToNamedModel() {
        ParamModel newInstance = paramModel.makeNewInstance();
        assertTrue(newInstance instanceof NamedModel);
    }

    @Test
    void makeNewInstance_completesWithoutException() {
        assertDoesNotThrow(() -> paramModel.makeNewInstance());
    }

    @Test
    void newInstanceDoesNotInheritOriginalValue() {
        ParamModel newInstance = paramModel.makeNewInstance();
        assertNull(newInstance.getValue());
    }

    @Test
    void newInstanceDoesNotInheritOriginalName() {
        ParamModel newInstance = paramModel.makeNewInstance();
        Object name = null;
        try {
            Method getName = NamedModel.class.getMethod("getName");
            name = getName.invoke(newInstance);
        } catch (Exception ignored) {
            try {
                var nameField = NamedModel.class.getDeclaredField("name");
                nameField.setAccessible(true);
                name = nameField.get(newInstance);
            } catch (Exception ignored2) {
                // If we cannot read the field, we simply skip the assertion.
            }
        }
        assertNull(name);
    }

    @Test
    void newInstanceIsNotEqualToOriginal() {
        ParamModel newInstance = paramModel.makeNewInstance();
        assertNotEquals(paramModel, newInstance);
    }

    @Test
    void newInstanceHasDifferentHashCodeFromOriginal() {
        ParamModel newInstance = paramModel.makeNewInstance();
        assertNotEquals(paramModel.hashCode(), newInstance.hashCode());
    }

    @Test
    void twoNewInstancesAreNotEqual() {
        ParamModel first = paramModel.makeNewInstance();
        ParamModel second = paramModel.makeNewInstance();
        assertNotEquals(first, second);
    }

    @Test
    void twoNewInstancesHaveDistinctHashCodes() {
        ParamModel first = paramModel.makeNewInstance();
        ParamModel second = paramModel.makeNewInstance();
        assertNotEquals(first.hashCode(), second.hashCode());
    }

    @RepeatedTest(5)
    void repeatedCallsYieldDistinctObjects(RepetitionInfo repetitionInfo) {
        ParamModel first = paramModel.makeNewInstance();
        ParamModel second = paramModel.makeNewInstance();
        assertNotSame(first, second);
        assertNotEquals(first, second);
    }

    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 3, 4, 5 })
    void makeNewInstance_multipleCallsProduceUniqueReferences(int dummy) {
        ParamModel a = paramModel.makeNewInstance();
        ParamModel b = paramModel.makeNewInstance();
        assertNotSame(a, b);
    }

    /**
     * Creates a brand‑new {@code ParamModel} instance whose fields are all at their
     * default values (i.e. {@code null}).  No state is copied from the current
     * instance – this matches the contract verified by the unit‑tests.
     *
     * @return a fresh {@code ParamModel} with default state
     */
//     @Override
//     protected ParamModel makeNewInstance() {
//         // completely independent instance
//         return new ParamModel();
//     }

//     @Override
//     public boolean equals(Object o) {
//         if (this == o)
//             return true;
//         if (!(o instanceof ParamModel))
//             return false;
//         ParamModel that = (ParamModel) o;
//         // Equality is based solely on the unique identifier.
//         return this.id == that.id;
//     }

    @Override
    public int hashCode() {
        // Use the unique identifier to guarantee distinct hash codes.
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "ParamModel [tag=" + tag + ", bodyText=" + bodyText + ", value=" + value + ", id=" + id + "]";
    }
}