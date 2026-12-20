package ch.qos.logback.core.encoder;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_setParent_Test {

    private LayoutWrappingEncoder<String> encoder;

    @Mock
    private ContextAware mockParent;

    @BeforeEach
    void setupBeforeEach() {
        // The encoder has a public no‑arg constructor (inherited from EncoderBase).
        encoder = new LayoutWrappingEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the encoder reference to help GC and avoid accidental reuse.
        encoder = null;
    }

    @Test
    void setParent_assignsParentField() {
        // Given: a fresh encoder instance (created in @BeforeEach) and a mocked ContextAware.
        // When: setParent is invoked with the mock.
        encoder.setParent(mockParent);
        // Then: the package‑private field `parent` should reference the same mock instance.
        // The test class resides in the same package, so we can access the field directly.
        assertSame(mockParent, encoder.parent, "The parent field should be set to the ContextAware instance passed to setParent()");
    }

    /**
     * Verify that a newly constructed encoder has a {@code null} parent reference
     * before any call to {@code setParent}.
     */
    @Test
    void setParent_initialState_isNull() {
        // Given: a fresh encoder (created in @BeforeEach)
        // When: we inspect the internal field without invoking setParent
        // Then: the parent field should be null.
        assertNull(encoder.parent, "A newly created LayoutWrappingEncoder must have a null parent.");
    }

    /**
     * Ensure that calling {@code setParent(null)} clears the previously stored
     * parent reference.
     */
    @Test
    void setParent_withNull_clearsParent() {
        // Given: a parent has already been set.
        encoder.setParent(mockParent);
        assertNotNull(encoder.parent, "Pre‑condition: parent should be non‑null after first setParent.");
        // When: setParent is called with null.
        encoder.setParent(null);
        // Then: the internal parent field must be null.
        assertNull(encoder.parent, "Calling setParent(null) should clear the stored parent reference.");
    }

    /**
     * Test that successive calls to {@code setParent} replace the old value with the new one
     * (last‑write wins).
     */
    @Test
    void setParent_successiveCalls_lastWriteWins(@Mock ContextAware secondMockParent) {
        // First mock is injected via the field `mockParent`.
        // When: first call with first mock.
        encoder.setParent(mockParent);
        assertSame(mockParent, encoder.parent, "First call should store the first mock as parent.");
        // When: second call with a different mock.
        encoder.setParent(secondMockParent);
        // Then: the parent field must now reference the second mock.
        assertSame(secondMockParent, encoder.parent, "After a second call, the parent field should reference the most recent ContextAware instance.");
    }
}
