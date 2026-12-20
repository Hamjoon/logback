package ch.qos.logback.core.encoder;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_setParent_Test {

    /**
     * Instance of the class under test.
     */
    private LayoutWrappingEncoder<String> encoder;

    /**
     * Mocked {@link ContextAware} that will be passed to {@code setParent}.
     */
    @Mock
    private ContextAware mockContextAware;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder for every test to avoid state leakage.
        encoder = new LayoutWrappingEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear references – not strictly necessary but keeps the
        // test tidy and mirrors typical teardown patterns.
        encoder = null;
    }

    @Test
    @DisplayName("setParent assigns the provided ContextAware instance")
    void setParent_assignsProvidedInstance() {
        // GIVEN
        // mockContextAware is already injected by MockitoExtension
        // WHEN
        encoder.setParent(mockContextAware);
        // THEN
        assertSame(mockContextAware, encoder.parent, "The parent field should reference the ContextAware instance passed to setParent");
    }

    @Test
    @DisplayName("setParent with null clears the parent reference")
    void setParent_withNullClearsParent() {
        // GIVEN
        // set a non‑null parent first
        encoder.setParent(mockContextAware);
        // WHEN
        encoder.setParent(null);
        // THEN
        assertNull(encoder.parent, "The parent field should be null after calling setParent with null");
    }

    @Test
    @DisplayName("setParent overwrites previous value on subsequent calls")
    void setParent_multipleCallsOverwritePrevious() {
        // GIVEN
        // First mock (already provided by @Mock)
        ContextAware firstParent = mockContextAware;
        // Second mock created explicitly for this test
        ContextAware secondParent = org.mockito.Mockito.mock(ContextAware.class);
        // WHEN
        // first assignment
        encoder.setParent(firstParent);
        // second assignment
        encoder.setParent(secondParent);
        // THEN
        assertSame(secondParent, encoder.parent, "After the second call, the parent field should hold the second ContextAware instance, overwriting the first");
    }
}
