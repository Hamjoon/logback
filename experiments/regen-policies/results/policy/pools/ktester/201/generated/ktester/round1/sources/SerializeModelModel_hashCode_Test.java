package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class SerializeModelModel_hashCode_Test {

    /**
     * Instance used in the individual tests.
     */
    private SerializeModelModel model;

    @BeforeEach
    void setupBeforeEach() {
        model = new SerializeModelModel();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary.
        model = null;
    }

    @Test
    @DisplayName("hashCode combines identity hash and file value")
    void hashCode_includesSuperHashAndFile() {
        // given
        String fileName = "testFile.log";
        model.setFile(fileName);
        // when
        int actualHash = model.hashCode();
        // then
        int expectedHash = Objects.hash(System.identityHashCode(model), fileName);
        assertEquals(expectedHash, actualHash, "hashCode should be computed from identity hash and file value");
    }

    @Test
    @DisplayName("hashCode changes when file changes")
    void hashCode_changesWhenFileChanges() {
        // given
        model.setFile("first.log");
        int hashFirst = model.hashCode();
        // when
        model.setFile("second.log");
        int hashSecond = model.hashCode();
        // then
        assertNotEquals(hashFirst, hashSecond, "Changing the file field must affect the hashCode result");
    }

    @Test
    @DisplayName("hashCode works with null file")
    void hashCode_withNullFile() {
        // given
        model.setFile(null);
        // when
        int actualHash = model.hashCode();
        // then
        int expectedHash = Objects.hash(System.identityHashCode(model), null);
        assertEquals(expectedHash, actualHash, "hashCode must correctly handle a null file field");
    }
}
