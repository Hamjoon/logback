package ch.qos.logback.core.joran.event.stax;

import javax.xml.stream.Location;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link StaxEvent#getName()}.
 *
 * The tests verify that the {@code getName()} method returns the exact
 * string that was supplied to the {@link StaxEvent} constructor.
 *
 * No private members are accessed directly; only the public API is used.
 */
@ExtendWith(MockitoExtension.class)
class StaxEvent_getName_Test{

    /** The name supplied to the {@link StaxEvent} under test. */
    private static final String SAMPLE_NAME = "sampleEvent";

    /** Mocked {@link Location} – required by the {@link StaxEvent} constructor. */
    @Mock
    private Location mockLocation;

    /** Instance of the class under test. */
    private StaxEvent event;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // The mock is injected by MockitoExtension; we just create the SUT.
        event = new StaxEvent(SAMPLE_NAME, mockLocation);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental cross‑test leakage.
        event = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    @Test
    @DisplayName("getName() returns the name supplied to the constructor")
    void getName_returnsSuppliedName() {
        // Given – event is already created in @BeforeEach

        // When
        String actualName = event.getName();

        // Then
        assertEquals(SAMPLE_NAME, actualName,
                "The name returned by getName() should match the constructor argument");
    }

    @Test
    @DisplayName("Multiple StaxEvent instances each retain their own name")
    void getName_multipleInstances_independentNames() {
        // Given
        String firstName = "firstEvent";
        String secondName = "secondEvent";

        StaxEvent firstEvent = new StaxEvent(firstName, mockLocation);
        StaxEvent secondEvent = new StaxEvent(secondName, mockLocation);

        // When
        String nameFromFirst = firstEvent.getName();
        String nameFromSecond = secondEvent.getName();

        // Then
        assertAll(
                () -> assertEquals(firstName, nameFromFirst,
                        "First instance should return its own name"),
                () -> assertEquals(secondName, nameFromSecond,
                        "Second instance should return its own name")
        );
    }
}