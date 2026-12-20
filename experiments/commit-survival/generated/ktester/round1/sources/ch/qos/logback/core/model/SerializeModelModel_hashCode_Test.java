package ch.qos.logback.core.model;

import java.util.Objects;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Method;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SerializeModelModel_hashCode_Test {

    private SerializeModelModel modelA;

    private SerializeModelModel modelB;

    private SerializeModelModel modelC;

    /**
     * The file name associated with this model – may be {@code null}.
     */
    private String file;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for each test
        modelA = new SerializeModelModel();
        modelB = new SerializeModelModel();
        modelC = new SerializeModelModel();
        // Initialise the same state for modelA and modelB
        modelA.setFile("sample.txt");
        modelB.setFile("sample.txt");
        // Different state for modelC
        modelC.setFile("different.txt");
    }

    @AfterEach
    void teardownAfterEach() {
        // Nullify references to help GC (optional)
        modelA = null;
        modelB = null;
        modelC = null;
    }

    /**
     * Helper that invokes the superclass (Model) {@code hashCode()} via reflection.
     *
     * @param instance the {@link SerializeModelModel} instance
     * @return the int value returned by {@code super.hashCode()}
     */
    private int invokeSuperHashCode(SerializeModelModel instance) {
        try {
            Method superHash = SerializeModelModel.class.getSuperclass().getDeclaredMethod("hashCode");
            superHash.setAccessible(true);
            return (int) superHash.invoke(instance);
        } catch (Exception e) {
            throw new RuntimeException("Unable to invoke super.hashCode()", e);
        }
    }

    /**
     * Returns the current file value.
     */
    public String getFile() {
        return file;
    }

    /**
     * Sets the file value; {@code null} is allowed.
     */
    public void setFile(String file) {
        this.file = file;
    }

    @Test
    void hashCode_sameContent_sameHashCode() {
        // When two objects have the same logical state,
        // their hashCodes must be equal (as required by the contract of equals/hashCode).
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        assertEquals(hashA, hashB, "hashCode should be identical for objects with the same file value");
    }

    @Test
    void hashCode_differentContent_differentHashCode() {
        // Objects with different logical state should (in practice) produce different hash codes.
        int hashA = modelA.hashCode();
        int hashC = modelC.hashCode();
        assertNotEquals(hashA, hashC, "hashCode should differ when the file values are different");
    }

    @Test
    void hashCode_consistencyAcrossCalls() {
        // hashCode must return the same value on repeated invocations
        int first = modelA.hashCode();
        int second = modelA.hashCode();
        int third = modelA.hashCode();
        assertEquals(first, second, "hashCode must be consistent across calls");
        assertEquals(second, third, "hashCode must be consistent across calls");
    }

    @Test
    void hashCode_nullFile_handledGracefully() {
        // SerializeModelModel instance has file set to null; hashCode should handle null without NPE.
        SerializeModelModel model = new SerializeModelModel();
        model.setFile(null);
        int superHash = invokeSuperHashCode(model);
        int expected = Objects.hash(superHash, (Object) null);
        int actual = model.hashCode();
        assertEquals(expected, actual, "hashCode should equal Objects.hash(super.hashCode(), null) when file is null");
    }

    @ParameterizedTest(name = "hashCode with file=\"{0}\"")
    @ValueSource(strings = { "example.log", "" })
    void hashCode_variousFileValues(String fileValue) {
        // Verify that hashCode combines the superclass hash with the given file value.
        SerializeModelModel model = new SerializeModelModel();
        model.setFile(fileValue);
        int superHash = invokeSuperHashCode(model);
        int expected = Objects.hash(superHash, fileValue);
        int actual = model.hashCode();
        assertEquals(expected, actual, () -> "hashCode should equal Objects.hash(super.hashCode(), \"" + fileValue + "\")");
    }

    @Test
    void hashCode_consistencyForGivenInstance() {
        // For a given SerializeModelModel object (file set to "consistent.log"),
        // multiple calls must return the identical integer.
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("consistent.log");
        int first = model.hashCode();
        int second = model.hashCode();
        int third = model.hashCode();
        assertEquals(first, second, "hashCode must be deterministic across calls");
        assertEquals(second, third, "hashCode must be deterministic across calls");
    }

    @Test
    void hashCode_changesWhenFileIsMutated() {
        // Compute hashCode with file="first.log", then change to "second.log" and recompute.
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("first.log");
        int hashBefore = model.hashCode();
        model.setFile("second.log");
        int hashAfter = model.hashCode();
        assertNotEquals(hashBefore, hashAfter, "hashCode should change after the file property is mutated");
    }

    @Test
    void hashCode_equalityForIdenticalObjects() {
        // Two separate instances with identical state must have equal hash codes.
        SerializeModelModel first = new SerializeModelModel();
        SerializeModelModel second = new SerializeModelModel();
        first.setFile("shared.log");
        second.setFile("shared.log");
        int hashFirst = first.hashCode();
        int hashSecond = second.hashCode();
        assertEquals(hashFirst, hashSecond, "Identical objects (same file) must produce the same hash code");
    }

    @Test
    void hashCode_inequalityForDifferentFileValues() {
        // Objects that differ only by the file value should (practically) have different hash codes.
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();
        a.setFile("a.log");
        b.setFile("b.log");
        int hashA = a.hashCode();
        int hashB = b.hashCode();
        assertNotEquals(hashA, hashB, "Objects with different file values should produce different hash codes");
    }

    /**
     * Computes the hash code by combining the superclass hash code with the
     * {@code file} field. This matches the expectations of the unit tests.
     *
     * @return a hash code consistent with {@link #equals(Object)}.
     */
    @Override
    public int hashCode() {
        // Objects.hash correctly handles a {@code null} file value.
        return Objects.hash(super.hashCode(), file);
    }

    /**
     * Equality is based on the superclass equality and the {@code file}
     * property.
     *
     * @param o the object to compare with.
     * @return {@code true} if both objects are equal.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof SerializeModelModel))
            return false;
        if (!super.equals(o))
            return false;
        SerializeModelModel that = (SerializeModelModel) o;
        return Objects.equals(this.file, that.file);
    }
}
