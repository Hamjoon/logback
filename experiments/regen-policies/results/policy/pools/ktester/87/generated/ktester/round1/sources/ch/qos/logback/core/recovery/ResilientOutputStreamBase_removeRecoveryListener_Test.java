package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_removeRecoveryListener_Test {

    private TestResilientOutputStream resilientOs;

    @Mock
    private RecoveryListener mockListener;

    /**
     * Concrete implementation of the abstract class so we can instantiate it.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        @Override
        public String getDescription() {
            return "test";
        }

        @Override
        public OutputStream openNewOutputStream() throws IOException {
            // a simple in‑memory stream – the actual content is irrelevant for the tests
            return new ByteArrayOutputStream();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        resilientOs = new TestResilientOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the stream is closed after each test to avoid resource leaks.
        try {
            resilientOs.close();
        } catch (IOException ignored) {
        }
    }

    /**
     * Helper that uses reflection to read the size of the protected {@code recoveryListeners} list.
     */
    private int getRecoveryListenersSize() throws NoSuchFieldException, IllegalAccessException {
        Field field = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<RecoveryListener> list = (List<RecoveryListener>) field.get(resilientOs);
        return list.size();
    }

    /**
     * Helper that returns the actual list of listeners (for containment checks).
     */
    private List<RecoveryListener> getRecoveryListeners() throws NoSuchFieldException, IllegalAccessException {
        Field field = ResilientOutputStreamBase.class.getDeclaredField("recoveryListeners");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<RecoveryListener> list = (List<RecoveryListener>) field.get(resilientOs);
        return list;
    }

    /**
     * Passing {@code null} to {@code removeRecoveryListener} must not throw and must leave the list unchanged.
     */
    @Test
    void removeNullListener_shouldDoNothingAndNotThrow() throws IOException, NoSuchFieldException, IllegalAccessException {
        // given: a listener already registered
        resilientOs.addRecoveryListener(mockListener);
        int sizeBefore = getRecoveryListenersSize();
        // when: we call removeRecoveryListener with null
        assertDoesNotThrow(() -> resilientOs.removeRecoveryListener(null));
        // then: the internal list size must stay the same and the existing listener still receives callbacks
        assertEquals(sizeBefore, getRecoveryListenersSize(), "Internal listener list size should be unchanged after removing null");
        resilientOs.postIOFailure(new IOException("null-test"));
        // No verification of interactions is performed here because the purpose of this test
        // is only to ensure that passing null does not alter the listener list or throw.
    }
}
