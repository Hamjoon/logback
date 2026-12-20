package ch.qos.logback.core.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeStringValue_Test {

    /**
     * Spy instance of {@link DirectJson} used in the tests.
     */
    private DirectJson directJsonSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real DirectJson object and wrap it with a Mockito spy.
        // This allows us to verify internal method calls without accessing private state.
        directJsonSpy = spy(new DirectJson());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interference between tests.
        directJsonSpy = null;
    }

    @Test
    void writeStringValue_delegatesToWriteStringAndWriteEntrySep_inCorrectOrder() {
        // GIVEN
        String key = "sampleKey";
        String value = "sampleValue";
        // WHEN
        directJsonSpy.writeStringValue(key, value);
        // THEN
        // Verify that the outer method itself was invoked.
        verify(directJsonSpy).writeStringValue(key, value);
        // Verify that the three internal methods are invoked in the expected order.
        InOrder inOrder = inOrder(directJsonSpy);
        inOrder.verify(directJsonSpy).writeString(key);
        inOrder.verify(directJsonSpy).writeEntrySep();
        inOrder.verify(directJsonSpy).writeString(value);
        // Additionally ensure that no other interactions have taken place.
        verifyNoMoreInteractions(directJsonSpy);
    }
}
