package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Modifier;

@ExtendWith(MockitoExtension.class)
class ConfigurationWatchListUtil_addInfo_Test {

    /**
     * Mocked Context used in every test
     */
    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        mockContext = mock(Context.class);
    }

    /**
     * Verifies that {@code ConfigurationWatchListUtil.addInfo(Context,String)}
     * creates an {@link InfoStatus} with the supplied message and forwards it to
     * {@link ConfigurationWatchListUtil#addStatus(Context,Status)}.
     */
    @Test
    void addInfoShouldCreateInfoStatusAndDelegateToAddStatus() {
        // GIVEN
        final String testMessage = "test info message";
        AtomicReference<Context> capturedContext = new AtomicReference<>();
        AtomicReference<Status> capturedStatus = new AtomicReference<>();
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class, CALLS_REAL_METHODS)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.addStatus(any(Context.class), any(Status.class))).thenAnswer(invocation -> {
                capturedContext.set(invocation.getArgument(0));
                capturedStatus.set(invocation.getArgument(1));
                // void method
                return null;
            });
            // WHEN
            ConfigurationWatchListUtil.addInfo(mockContext, testMessage);
            // THEN
            mockedStatic.verify(() -> ConfigurationWatchListUtil.addStatus(any(Context.class), any(Status.class)), times(1));
            assertSame(mockContext, capturedContext.get(), "The Context passed to addStatus should be the one supplied to addInfo");
            assertNotNull(capturedStatus.get(), "Status argument must not be null");
            assertTrue(capturedStatus.get() instanceof InfoStatus, "Status argument should be an instance of InfoStatus");
            InfoStatus infoStatus = (InfoStatus) capturedStatus.get();
            assertEquals(testMessage, infoStatus.getMessage(), "InfoStatus should contain the message supplied to addInfo");
            assertSame(ConfigurationWatchListUtil.origin, infoStatus.getOrigin(), "InfoStatus origin must be ConfigurationWatchListUtil.origin");
        }
    }

    /**
     * Null message should be accepted – the created {@link InfoStatus} may hold a null
     * message and must still be forwarded to {@code addStatus}.
     */
    @Test
    void addInfoNullMessageIsHandledGracefully() {
        final String testMessage = null;
        AtomicReference<Status> capturedStatus = new AtomicReference<>();
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class, CALLS_REAL_METHODS)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.addStatus(any(Context.class), any(Status.class))).thenAnswer(invocation -> {
                capturedStatus.set(invocation.getArgument(1));
                return null;
            });
            ConfigurationWatchListUtil.addInfo(mockContext, testMessage);
            mockedStatic.verify(() -> ConfigurationWatchListUtil.addStatus(any(Context.class), any(Status.class)), times(1));
            assertNotNull(capturedStatus.get(), "Status must be created even when message is null");
            assertTrue(capturedStatus.get() instanceof InfoStatus);
            InfoStatus infoStatus = (InfoStatus) capturedStatus.get();
            assertNull(infoStatus.getMessage(), "InfoStatus message should be null");
        }
    }

    /**
     * When the supplied {@code Context} is {@code null} the call should eventually
     * result in a {@link NullPointerException}.  We simulate this by letting the
     * stubbed {@code addStatus} throw NPE when it receives a null context.
     */
    @Test
    void addInfoNullContextThrowsNullPointerException() {
        final String msg = "any";
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class, CALLS_REAL_METHODS)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.addStatus(isNull(), any(Status.class))).thenThrow(new NullPointerException("Context is null"));
            NullPointerException npe = assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addInfo(null, msg));
            assertEquals("Context is null", npe.getMessage());
        }
    }

    /**
     * Verifies that {@code addInfo} forwards exactly one call to {@code addStatus}
     * with the same context and an {@link InfoStatus} containing the expected message.
     */
    @Test
    void addInfoInvokesAddStatusExactlyOnce() {
        final String msg = "Watch list updated";
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class, CALLS_REAL_METHODS)) {
            // No need to stub the void method – we only want to verify the interaction.
            ConfigurationWatchListUtil.addInfo(mockContext, msg);
            mockedStatic.verify(() -> ConfigurationWatchListUtil.addStatus(eq(mockContext), any(Status.class)), times(1));
        }
    }

    /**
     * Empty string message should be stored unchanged in the created {@link InfoStatus}.
     */
    @Test
    void addInfoEmptyMessageIsAccepted() {
        final String msg = "";
        AtomicReference<Status> capturedStatus = new AtomicReference<>();
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class, CALLS_REAL_METHODS)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.addStatus(any(Context.class), any(Status.class))).thenAnswer(invocation -> {
                capturedStatus.set(invocation.getArgument(1));
                return null;
            });
            ConfigurationWatchListUtil.addInfo(mockContext, msg);
            InfoStatus infoStatus = (InfoStatus) capturedStatus.get();
            assertEquals("", infoStatus.getMessage(), "InfoStatus should keep the empty string as its message");
        }
    }

    /**
     * Whitespace‑only messages must be preserved verbatim.
     */
    @Test
    void addInfoWhitespaceOnlyMessageIsPreserved() {
        final String msg = "   \t\n";
        AtomicReference<Status> capturedStatus = new AtomicReference<>();
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class, CALLS_REAL_METHODS)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.addStatus(any(Context.class), any(Status.class))).thenAnswer(invocation -> {
                capturedStatus.set(invocation.getArgument(1));
                return null;
            });
            ConfigurationWatchListUtil.addInfo(mockContext, msg);
            InfoStatus infoStatus = (InfoStatus) capturedStatus.get();
            assertEquals(msg, infoStatus.getMessage(), "InfoStatus should contain the exact whitespace‑only string");
        }
    }

    /**
     * If the {@link Context}'s {@code getStatusManager()} returns {@code null},
     * the underlying {@code addStatus} implementation would throw a {@link NullPointerException}.
     * We mimic that behaviour by making the stubbed {@code addStatus} call
     * {@code context.getStatusManager().add(status)}.
     */
    @Test
    void addInfoContextWithNullStatusManagerThrowsNPE() {
        final String msg = "any";
        // Mock a Context that returns null for getStatusManager()
        Context ctx = mock(Context.class);
        when(ctx.getStatusManager()).thenReturn(null);
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class, CALLS_REAL_METHODS)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.addStatus(any(Context.class), any(Status.class))).thenAnswer(invocation -> {
                Context c = invocation.getArgument(0);
                Status s = invocation.getArgument(1);
                // This line will throw NPE because getStatusManager() returns null.
                c.getStatusManager().add(s);
                return null;
            });
            assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addInfo(ctx, msg));
        }
    }

    /**
     * When {@code addStatus} throws an unchecked exception, {@code addInfo}
     * must not swallow it.
     */
    @Test
    void addInfoPropagatesUncheckedExceptionFromAddStatus() {
        final String msg = "trigger";
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class, CALLS_REAL_METHODS)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.addStatus(any(Context.class), any(Status.class))).thenThrow(new IllegalStateException("boom"));
            IllegalStateException ise = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.addInfo(mockContext, msg));
            assertEquals("boom", ise.getMessage());
        }
    }

    /**
     * Two sequential calls on the same context should result in two distinct
     * {@link InfoStatus} objects being forwarded to {@code addStatus}.
     */
    @Test
    void addInfoMultipleSequentialCallsAccumulateStatuses() {
        final String firstMsg = "first";
        final String secondMsg = "second";
        List<Status> capturedStatuses = new ArrayList<>();
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class, CALLS_REAL_METHODS)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.addStatus(any(Context.class), any(Status.class))).thenAnswer(invocation -> {
                capturedStatuses.add(invocation.getArgument(1));
                return null;
            });
            ConfigurationWatchListUtil.addInfo(mockContext, firstMsg);
            ConfigurationWatchListUtil.addInfo(mockContext, secondMsg);
            assertEquals(2, capturedStatuses.size(), "Two statuses should have been captured");
            assertTrue(capturedStatuses.get(0) instanceof InfoStatus);
            assertTrue(capturedStatuses.get(1) instanceof InfoStatus);
            assertEquals(firstMsg, ((InfoStatus) capturedStatuses.get(0)).getMessage());
            assertEquals(secondMsg, ((InfoStatus) capturedStatuses.get(1)).getMessage());
        }
    }

    /**
     * Special characters (newline, tab, Unicode) must be kept unchanged.
     */
    @Test
    void addInfoSpecialCharactersMessageIsPreserved() {
        final String msg = "Line1\nLine2\t\u2603";
        AtomicReference<Status> capturedStatus = new AtomicReference<>();
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class, CALLS_REAL_METHODS)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.addStatus(any(Context.class), any(Status.class))).thenAnswer(invocation -> {
                capturedStatus.set(invocation.getArgument(1));
                return null;
            });
            ConfigurationWatchListUtil.addInfo(mockContext, msg);
            InfoStatus infoStatus = (InfoStatus) capturedStatus.get();
            assertEquals(msg, infoStatus.getMessage(), "InfoStatus should contain the exact special‑character string");
        }
    }

    /**
     * If {@code Context.getStatusManager()} itself throws an unchecked exception,
     * {@code addInfo} must let it propagate.
     */
    @Test
    void addInfoContextGetStatusManagerThrowsException() {
        final String msg = "any message";
        Context ctx = mock(Context.class);
        when(ctx.getStatusManager()).thenThrow(new IllegalStateException("status manager broken"));
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class, CALLS_REAL_METHODS)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.addStatus(any(Context.class), any(Status.class))).thenAnswer(invocation -> {
                Context c = invocation.getArgument(0);
                Status s = invocation.getArgument(1);
                // will throw
                c.getStatusManager().add(s);
                return null;
            });
            IllegalStateException ise = assertThrows(IllegalStateException.class, () -> ConfigurationWatchListUtil.addInfo(ctx, msg));
            assertEquals("status manager broken", ise.getMessage());
        }
    }

    /**
     * If {@code StatusManager.add(Status)} throws an unchecked exception,
     * it must propagate through {@code addInfo}.
     */
    @Test
    void addInfoStatusManagerAddThrowsException() {
        final String msg = "any message";
        StatusManager sm = mock(StatusManager.class);
        doThrow(new RuntimeException("add failed")).when(sm).add(any(Status.class));
        Context ctx = mock(Context.class);
        when(ctx.getStatusManager()).thenReturn(sm);
        try (MockedStatic<ConfigurationWatchListUtil> mockedStatic = Mockito.mockStatic(ConfigurationWatchListUtil.class, CALLS_REAL_METHODS)) {
            mockedStatic.when(() -> ConfigurationWatchListUtil.addStatus(any(Context.class), any(Status.class))).thenAnswer(invocation -> {
                Context c = invocation.getArgument(0);
                Status s = invocation.getArgument(1);
                // throws RuntimeException
                c.getStatusManager().add(s);
                return null;
            });
            RuntimeException re = assertThrows(RuntimeException.class, () -> ConfigurationWatchListUtil.addInfo(ctx, msg));
            assertEquals("add failed", re.getMessage());
        }
    }

    /**
     * Sets the static final field {@code origin} to {@code null} via reflection.
     * The subsequent call to {@code addInfo} should cause the {@link InfoStatus}
     * constructor to throw a {@link NullPointerException}.
     */
    @Test
    void addInfoWithNullOriginFieldThrowsNullPointerException() throws Exception {
        // Preserve original value to restore after test
        Field originField = ConfigurationWatchListUtil.class.getDeclaredField("origin");
        originField.setAccessible(true);
        Object originalOrigin = originField.get(null);
        try {
            // Remove the final modifier so we can set the field to null
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(originField, originField.getModifiers() & ~Modifier.FINAL);
            // Set the static field to null
            originField.set(null, null);
            // The failure should happen before addStatus is invoked, so no stubbing is required.
            NullPointerException npe = assertThrows(NullPointerException.class, () -> ConfigurationWatchListUtil.addInfo(mockContext, "test"));
            assertNotNull(npe);
        } finally {
            // Restore the original value and final modifier
            originField.set(null, originalOrigin);
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(originField, originField.getModifiers() | Modifier.FINAL);
        }
    }
}
