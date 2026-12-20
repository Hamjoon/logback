package ch.qos.logback.core;

import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_getStatusManager_Test{

    private ContextBase context;

    @Mock
    private StatusManager mockedStatusManager;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ContextBase for each test
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    @Test
    void getStatusManager_returnsNonNullInstance() {
        StatusManager sm = context.getStatusManager();
        assertNotNull(sm, "StatusManager should never be null");
    }

    @Test
    void getStatusManager_returnsBasicStatusManagerByDefault() {
        StatusManager sm = context.getStatusManager();
        assertTrue(sm instanceof BasicStatusManager,
                "Default StatusManager should be an instance of BasicStatusManager");
    }

    @Test
    void setStatusManager_changesReturnedInstance() {
        // Replace the default manager with a mock
        context.setStatusManager(mockedStatusManager);

        // Verify that getStatusManager now returns the mock we set
        StatusManager retrieved = context.getStatusManager();
        assertSame(mockedStatusManager, retrieved,
                "After setting a new StatusManager, getStatusManager should return the same instance");
    }
}