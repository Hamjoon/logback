package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StatusListenerAsList_getStatusList_Test {

    private StatusListenerAsList listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test so that tests are isolated.
        listener = new StatusListenerAsList();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse.
        listener = null;
    }

    /**
     * Supplies different counts of status events to be added.
     */
    private static Stream<Integer> statusProvider() {
        return Stream.of(0, 1, 5, 10);
    }

    @Test
    @DisplayName("getStatusList() returns an empty list on a newly created listener")
    void returnsEmptyListInitially() {
        // given – a freshly created listener (handled in @BeforeEach)
        // when
        List<Status> result = listener.getStatusList();
        // then
        assertNotNull(result, "The returned list should never be null");
        assertTrue(result.isEmpty(), "The list should be empty for a new listener");
    }

    @Test
    @DisplayName("getStatusList() returns the same list instance on subsequent calls")
    void returnsSameInstanceOnRepeatedCalls() {
        // given
        List<Status> firstCall = listener.getStatusList();
        // when
        List<Status> secondCall = listener.getStatusList();
        // then
        assertSame(firstCall, secondCall, "Multiple invocations of getStatusList() must return the identical list object");
    }

    @Test
    @DisplayName("Modifying the list obtained from getStatusList() reflects in the listener")
    void modificationsThroughReturnedListAreVisible() {
        // given
        List<Status> list = listener.getStatusList();
        // using a concrete Status implementation
        Status dummyStatus = new ErrorStatus("dummy", null);
        // when
        list.add(dummyStatus);
        // then
        assertEquals(1, listener.getStatusList().size(), "Changes made to the returned list should be reflected in the listener's internal state");
        assertSame(dummyStatus, listener.getStatusList().get(0), "The stored element should be exactly the one that was added");
    }

    @Test
    @DisplayName("addStatusEvent(Status) adds the status to the internal list")
    void addStatusEventAddsStatusToList() {
        // given
        Status status = new WarnStatus("warning message", null);
        // when
        listener.addStatusEvent(status);
        // then
        List<Status> list = listener.getStatusList();
        assertEquals(1, list.size(), "List should contain exactly one status after addStatusEvent");
        assertSame(status, list.get(0), "The status stored should be the same instance passed to addStatusEvent");
    }

    @ParameterizedTest(name = "[{index}] add {0} statuses")
    @MethodSource("statusProvider")
    @DisplayName("addStatusEvent(Status) correctly accumulates multiple statuses")
    void addMultipleStatusesReflectInList(int count) {
        // given
        for (int i = 0; i < count; i++) {
            listener.addStatusEvent(new InfoStatus("msg-" + i, null));
        }
        // when
        List<Status> list = listener.getStatusList();
        // then
        assertEquals(count, list.size(), "List size should match the number of added status events");
        // verify order and content
        for (int i = 0; i < count; i++) {
            assertEquals("msg-" + i, list.get(i).getMessage(), "Message at index " + i + " should match the one added");
        }
    }
}
