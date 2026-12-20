package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addInfo_Test {

    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    /**
     * concrete instance of the abstract class under test
     */
    DynamicConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of DynamicConverter
        converter = new DynamicConverter<Object>() {

            @Override
            public String convert(Object event) {
                // not needed for the addInfo test
                return null;
            }
        };
        // Wire the mocked Context and its StatusManager into the converter
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        converter.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        clearInvocations(mockContext, mockStatusManager);
    }

    @Test
    void addInfo_delegatesToContextStatusManager() {
        // given
        String testMessage = "test info message";
        // when
        converter.addInfo(testMessage);
        // then
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertNotNull(capturedStatus, "A Status should have been added to the StatusManager");
        assertTrue(capturedStatus instanceof InfoStatus, "The added Status should be an instance of InfoStatus");
        assertEquals(testMessage, capturedStatus.getMessage(), "The message of the added Status should match the one passed to addInfo");
    }

    /* -------------------------------------------------------------
     *  1. Basic message delegation
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] msg=''{0}''")
    @CsvSource({ "'Simple info message'" })
    void addInfo_basicMessage(String msg) {
        // when
        converter.addInfo(msg);
        // then – capture the Status added to the StatusManager
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        Status captured = captor.getValue();
        assertNotNull(captured, "A Status should have been added");
        assertTrue(captured instanceof InfoStatus, "Status must be of type InfoStatus");
        assertEquals(msg, captured.getMessage(), "The message stored in the Status must match the argument passed to addInfo");
    }

    /* -------------------------------------------------------------
     *  2. Null message handling
     * ------------------------------------------------------------- */
    @Test
    void addInfo_nullMessage() {
        // when
        converter.addInfo(null);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        Status captured = captor.getValue();
        assertNotNull(captured, "A Status should have been added even for null message");
        assertTrue(captured instanceof InfoStatus, "Status must be of type InfoStatus");
        // ContextAwareBase creates an InfoStatus with a null message (some implementations turn it to "null")
        String actualMessage = captured.getMessage();
        assertTrue(actualMessage == null || "null".equals(actualMessage), "Message should be null or the literal string \"null\"");
    }

    /* -------------------------------------------------------------
     *  3. Empty string message
     * ------------------------------------------------------------- */
    @Test
    void addInfo_emptyString() {
        // when
        converter.addInfo("");
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        Status captured = captor.getValue();
        assertNotNull(captured);
        assertTrue(captured instanceof InfoStatus);
        assertEquals("", captured.getMessage(), "The empty string must be preserved in the Status message");
    }

    /* -------------------------------------------------------------
     *  4. Multiple sequential calls – order & count preservation
     * ------------------------------------------------------------- */
    @Test
    void addInfo_multipleSequentialCalls() {
        // given
        String[] msgs = { "First message", "Second message", "Third message" };
        // when – invoke addInfo three times
        for (String m : msgs) {
            converter.addInfo(m);
        }
        // then – capture all Status objects in order
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(3)).add(captor.capture());
        List<Status> captured = captor.getAllValues();
        assertEquals(3, captured.size(), "Exactly three Status objects should have been added");
        for (int i = 0; i < msgs.length; i++) {
            Status s = captured.get(i);
            assertTrue(s instanceof InfoStatus, "Each Status must be an InfoStatus");
            assertEquals(msgs[i], s.getMessage(), "Message of Status #" + (i + 1) + " must match the corresponding input");
        }
    }

    /* -------------------------------------------------------------
     *  5. Started flag does NOT influence addInfo behaviour
     * ------------------------------------------------------------- */
    @Test
    void addInfo_startedFlagIrrelevant() throws Exception {
        // set the protected 'started' flag to true via reflection
        Field startedField = DynamicConverter.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(converter, true);
        // when
        converter.addInfo("Message while started");
        // then – same expectations as a normal call
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        Status captured = captor.getValue();
        assertNotNull(captured);
        assertTrue(captured instanceof InfoStatus);
        assertEquals("Message while started", captured.getMessage(), "Message must be recorded regardless of the started flag");
    }

    /* -------------------------------------------------------------
     *  6. Very long message handling (10,000 characters)
     * ------------------------------------------------------------- */
    @Test
    void addInfo_longMessage() {
        // given a long string of 10,000 'A's
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('A');
        }
        String longMsg = sb.toString();
        // when
        converter.addInfo(longMsg);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager).add(captor.capture());
        Status captured = captor.getValue();
        assertNotNull(captured);
        assertTrue(captured instanceof InfoStatus);
        assertEquals(10_000, captured.getMessage().length(), "The captured message length must be exactly 10,000 characters");
        assertEquals(longMsg, captured.getMessage(), "The captured message must be identical to the long input string");
    }
}