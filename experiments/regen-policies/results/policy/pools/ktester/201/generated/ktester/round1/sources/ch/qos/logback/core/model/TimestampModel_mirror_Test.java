package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimestampModel_mirror_Test {

    /**
     * Target instance on which {@code mirror} will be invoked.
     */
    private TimestampModel target;

    /**
     * Source instance that provides the state to be mirrored.
     */
    private TimestampModel source;

    @BeforeEach
    void setupBeforeEach() {
        // Create fresh instances for each test to avoid cross‑test contamination.
        target = new TimestampModel();
        source = new TimestampModel();
        // Populate the source with distinct, non‑default values.
        source.setKey("sourceKey");
        source.setDatePattern("yyyy-MM-dd");
        source.setTimeReference("epoch");
        source.setScopeStr("contextBirth");
        // If NamedModel defines additional mutable fields, they should be set here
        // via its public API (e.g., setName(...)). For this example we only have 'key'.
    }

    @AfterEach
    void teardownAfterEach() {
        // Nullify references to help GC and to make test failures easier to diagnose.
        target = null;
        source = null;
    }

    @Test
    @DisplayName("mirror copies all fields from source to target")
    void testMirrorCopiesAllFields() {
        // When: mirror the source state onto the target
        target.mirror(source);
        // Then: all fields defined in TimestampModel must be equal
        assertEquals(source.getKey(), target.getKey(), "Key should be copied from source to target");
        assertEquals(source.getDatePattern(), target.getDatePattern(), "Date pattern should be copied from source to target");
        assertEquals(source.getTimeReference(), target.getTimeReference(), "Time reference should be copied from source to target");
        assertEquals(source.getScopeStr(), target.getScopeStr(), "Scope string should be copied from source to target");
        // Additionally, verify that the superclass state (NamedModel) is also copied.
        // Assuming NamedModel provides an accessor for its mutable state (e.g., getName()).
        // If such an accessor does not exist, this part can be omitted.
        // Example (uncomment if applicable):
        // assertEquals(source.getName(), target.getName(),
        //         "Superclass state should be copied by super.mirror(...).");
    }

    @Test
    @DisplayName("mirror with null argument should throw NullPointerException")
    void testMirrorWithNullArgument() {
        assertThrows(NullPointerException.class, () -> target.mirror(null), "Calling mirror with null should throw NPE");
    }

    @Test
    @DisplayName("mirror copies all fields from source to target (normal values)")
    void testMirrorCopiesAllFields_normalValues() {
        // arrange – source with distinct values
        source.setKey("myKey");
        source.setDatePattern("yyyy-MM-dd");
        source.setTimeReference("epoch");
        source.setScopeStr("global");
        // act
        target.mirror(source);
        // assert – every mutable property must be equal
        assertEquals(source.getKey(), target.getKey(), "Key should be copied");
        assertEquals(source.getDatePattern(), target.getDatePattern(), "Date pattern should be copied");
        assertEquals(source.getTimeReference(), target.getTimeReference(), "Time reference should be copied");
        assertEquals(source.getScopeStr(), target.getScopeStr(), "Scope string should be copied");
    }

    @Test
    @DisplayName("mirror propagates null field values")
    void testMirrorCopiesAllFields_nullValues() {
        // arrange – source fields are all null (default state)
        source.setKey(null);
        source.setDatePattern(null);
        source.setTimeReference(null);
        source.setScopeStr(null);
        // act
        target.mirror(source);
        // assert – target must now contain nulls as well
        assertNull(target.getKey(), "Key should become null");
        assertNull(target.getDatePattern(), "Date pattern should become null");
        assertNull(target.getTimeReference(), "Time reference should become null");
        assertNull(target.getScopeStr(), "Scope string should become null");
    }

    @Test
    @DisplayName("mirror copies empty strings correctly")
    void testMirrorCopiesAllFields_emptyStrings() {
        // arrange – source with empty strings
        source.setKey("");
        source.setDatePattern("");
        source.setTimeReference("");
        source.setScopeStr("");
        // act
        target.mirror(source);
        // assert – empty strings are copied verbatim
        assertEquals("", target.getKey(), "Key should be empty string");
        assertEquals("", target.getDatePattern(), "Date pattern should be empty string");
        assertEquals("", target.getTimeReference(), "Time reference should be empty string");
        assertEquals("", target.getScopeStr(), "Scope string should be empty string");
    }

    @Test
    @DisplayName("mirror overwrites pre‑existing target values")
    void testMirrorOverwritesExistingValues() {
        // arrange – target already contains some data
        target.setKey("oldKey");
        target.setDatePattern("oldPattern");
        target.setTimeReference("oldRef");
        target.setScopeStr("oldScope");
        // source with different data
        source.setKey("srcKey");
        source.setDatePattern("MM-dd");
        source.setTimeReference("boot");
        source.setScopeStr("session");
        // act
        target.mirror(source);
        // assert – target now matches source
        assertEquals(source.getKey(), target.getKey(), "Key should be overwritten");
        assertEquals(source.getDatePattern(), target.getDatePattern(), "Date pattern should be overwritten");
        assertEquals(source.getTimeReference(), target.getTimeReference(), "Time reference should be overwritten");
        assertEquals(source.getScopeStr(), target.getScopeStr(), "Scope string should be overwritten");
    }

    @Test
    @DisplayName("mirror with the same instance leaves fields unchanged")
    void testMirrorSelfNoChange() {
        // arrange – target (also source) with known values
        target.setKey("selfKey");
        target.setDatePattern("dd/MM/yyyy");
        target.setTimeReference("now");
        target.setScopeStr("local");
        // act – mirror onto itself
        target.mirror(target);
        // assert – values stay the same
        assertEquals("selfKey", target.getKey(), "Key should stay unchanged");
        assertEquals("dd/MM/yyyy", target.getDatePattern(), "Date pattern should stay unchanged");
        assertEquals("now", target.getTimeReference(), "Time reference should stay unchanged");
        assertEquals("local", target.getScopeStr(), "Scope string should stay unchanged");
    }

    @Test
    @DisplayName("mirror with a different Model subclass throws ClassCastException")
    void testMirrorWithDifferentModelSubclass() {
        // create a mock of the base Model that is NOT a TimestampModel
        Model otherModel = org.mockito.Mockito.mock(Model.class);
        assertThrows(ClassCastException.class, () -> target.mirror(otherModel), "Casting a non‑TimestampModel should result in ClassCastException");
    }
}
