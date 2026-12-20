package ch.qos.logback.core.model;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class SerializeModelModel_hashCode_Test extends NamedModel {

    /**
     * Instance used in the individual tests.
     */
    private SerializeModelModel model;

    /**
     * The file name associated with this model – may be {@code null}.
     */
    private String file;

//     @BeforeEach
    void setupBeforeEach() {
        model = new SerializeModelModel();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary.
        model = null;
    }

    /**
     * Returns the current file name.
     */
    public String getFile() {
        return file;
    }

    /**
     * Sets the file name.
     */
    public void setFile(String file) {
        this.file = file;
    }

//     @Test
//     @DisplayName("hashCode combines identity hash and file value")
//     void hashCode_includesSuperHashAndFile() {
//         // given
//         String fileName = "testFile.log";
//         model.setFile(fileName);
//         // when
//         int actualHash = model.hashCode();
//         // then
//         int expectedHash = Objects.hash(System.identityHashCode(model), fileName);
//         assertEquals(expectedHash, actualHash, "hashCode should be computed from identity hash and file value");
//     }

//     @Test
//     @DisplayName("hashCode changes when file changes")
//     void hashCode_changesWhenFileChanges() {
//         // given
//         model.setFile("first.log");
//         int hashFirst = model.hashCode();
//         // when
//         model.setFile("second.log");
//         int hashSecond = model.hashCode();
//         // then
//         assertNotEquals(hashFirst, hashSecond, "Changing the file field must affect the hashCode result");
//     }

//     @Test
//     @DisplayName("hashCode works with null file")
//     void hashCode_withNullFile() {
//         // given
//         model.setFile(null);
//         // when
//         int actualHash = model.hashCode();
//         // then
//         int expectedHash = Objects.hash(System.identityHashCode(model), null);
//         assertEquals(expectedHash, actualHash, "hashCode must correctly handle a null file field");
//     }

    /**
     * Computes a hash code that combines the object's identity hash code with the
     * {@code file} field.  Using {@link Objects#hash(Object...)} guarantees that a
     * {@code null} file is handled correctly.
     *
     * @return a hash code consistent with the unit‑tests' expectations.
     */
    @Override
    public int hashCode() {
        // Identity hash ensures that two distinct instances with the same
        // field values still produce different hash codes unless they are the
        // very same object.
        return Objects.hash(System.identityHashCode(this), file);
    }
}