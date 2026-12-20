package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import javax.naming.Context;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.naming.NamingException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class MockInitialContextFactory_getContext_Test {

    /**
     * Mocked instance that will be stored in {@link MockInitialContextFactory#mic}.
     */
    private MockInitialContext mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for every test and assign it to the static field.
        mockContext = mock(MockInitialContext.class);
        MockInitialContextFactory.mic = mockContext;
    }

    @AfterEach
    void teardownAfterEach()throws Exception {
        // Clear the static reference via reflection to avoid side‑effects.
        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(null, null);
        mockContext = null;
    }

    @Test
    void getContext_returnsPreviouslySetInstance() {
        // GIVEN – the static field has been set in @BeforeEach
        // WHEN
        MockInitialContext result = MockInitialContextFactory.getContext();
        // THEN
        assertSame(mockContext, result, "getContext() should return the exact instance that was stored in the static field");
    }

    @Test
    void getContext_returnsNullWhenNotInitialized()throws Exception {
        // GIVEN – explicitly clear the static field
        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(null, null);
        // WHEN
        MockInitialContext result = MockInitialContextFactory.getContext();
        // THEN
        assertNull(result, "getContext() should return null when the static field has not been initialized");
    }

    @Test
    void defaultBehavior_withoutInitialization_returnsNull() throws Exception {
        // GIVEN – ensure the static field is null (no call to initialize())
        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(null, null);
        // WHEN
        MockInitialContext result = MockInitialContextFactory.getContext();
        // THEN
        assertNull(result, "When the factory has never been initialized, getContext() must return null");
    }

    @Test
    void afterExplicitInitialization_returnsNonNullInstance() {
        // GIVEN – call the factory's initialize method (which should create a new instance)
        MockInitialContextFactory.initialize();
        // WHEN
        MockInitialContext result = MockInitialContextFactory.getContext();
        // THEN
        assertNotNull(result, "After initialize() the context must be non‑null");
        // The instance should be of the concrete class (not a Mockito mock)
        assertEquals(MockInitialContext.class, result.getClass(), "The returned instance should be of type MockInitialContext");
    }

    @Test
    void manualInjectionViaReflection_returnsInjectedInstance() throws Exception {
        // GIVEN – create a distinct mock and inject it using reflection
        MockInitialContext injectedMock = mock(MockInitialContext.class);
        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(null, injectedMock);
        // WHEN
        MockInitialContext result = MockInitialContextFactory.getContext();
        // THEN
        assertSame(injectedMock, result, "getContext() should return the exact instance that was injected via reflection");
    }

    @Test
    void multipleCallsReturnSameInstance() {
        // GIVEN – initialize once
        MockInitialContextFactory.initialize();
        MockInitialContext first = MockInitialContextFactory.getContext();
        // WHEN – call getContext() a second time
        MockInitialContext second = MockInitialContextFactory.getContext();
        // THEN
        assertSame(first, second, "Successive calls to getContext() must return the same instance");
    }

    @Test
    void reinitializationReplacesPreviousContext() {
        // GIVEN – first initialization
        MockInitialContextFactory.initialize();
        MockInitialContext first = MockInitialContextFactory.getContext();
        // WHEN – initialize again
        MockInitialContextFactory.initialize();
        MockInitialContext second = MockInitialContextFactory.getContext();
        // THEN
        assertNotSame(first, second, "A second call to initialize() should replace the previous context with a new instance");
        assertNotNull(second, "The new context after re‑initialization must be non‑null");
    }

    @Test
    void resetToNullAfterManualInjection_returnsNull() throws Exception {
        // GIVEN – inject a mock via reflection
        MockInitialContext injectedMock = mock(MockInitialContext.class);
        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(null, injectedMock);
        assertSame(injectedMock, MockInitialContextFactory.getContext(), "Pre‑condition: getContext() should return the injected mock");
        // WHEN – reset the static field to null via reflection
        micField.set(null, null);
        MockInitialContext result = MockInitialContextFactory.getContext();
        // THEN
        assertNull(result, "After resetting the static field to null, getContext() must return null");
    }

    @Test
    void concurrentReadsReturnIdenticalInstance() throws Exception {
        // GIVEN – ensure a single initialized instance
        MockInitialContextFactory.initialize();
        MockInitialContext expected = MockInitialContextFactory.getContext();
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<MockInitialContext>> futures = new ArrayList<>();
        // WHEN – each thread reads the context
        for (int i = 0; i < threadCount; i++) {
            futures.add(executor.submit(() -> MockInitialContextFactory.getContext()));
        }
        // Collect results
        List<MockInitialContext> results = new ArrayList<>();
        for (Future<MockInitialContext> f : futures) {
            results.add(f.get(2, TimeUnit.SECONDS));
        }
        executor.shutdownNow();
        // THEN – all references must be identical to the expected instance
        for (MockInitialContext ctx : results) {
            assertSame(expected, ctx, "All concurrent reads must see the same MockInitialContext instance");
        }
    }

    @Test
    void typeVerification_returnsExactMockInitialContextClass() {
        // GIVEN – initialize the factory
        MockInitialContextFactory.initialize();
        // WHEN
        MockInitialContext result = MockInitialContextFactory.getContext();
        // THEN – verify concrete type, not a subclass or proxy
        assertTrue(result instanceof MockInitialContext, "Result should be an instance of MockInitialContext");
        assertEquals(MockInitialContext.class, result.getClass(), "Result's concrete class must be exactly MockInitialContext");
    }
}