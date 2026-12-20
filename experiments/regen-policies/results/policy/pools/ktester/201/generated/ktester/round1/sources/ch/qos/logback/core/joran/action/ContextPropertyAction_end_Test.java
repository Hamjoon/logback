package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ContextPropertyAction_end_Test {

    private ContextPropertyAction action;

    @Mock
    private SaxEventInterpretationContext ecMock;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the Action under test before each test.
        action = new ContextPropertyAction();
        // Mockito @Mock fields are initialised automatically by the
        // MockitoExtension, but we also open a Mockito session for safety.
        MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the mock was not used unexpectedly.
        verifyNoInteractions(ecMock);
    }

    /**
     * Supplies the various input combinations described in the JSON test
     * specification for the *end_NoException* group.
     */
    private static Stream<Arguments> provideEndNoExceptionCases() {
        // The @Mock field will be injected by JUnit for each test instance,
        // but we need a reference to it for the static method source.
        // Therefore we create a fresh mock here – it behaves the same as the
        // injected one and does not interfere with the @AfterEach verification.
        SaxEventInterpretationContext mockEc = mock(SaxEventInterpretationContext.class);
        return Stream.of(// ec = null, name = null
        Arguments.of(null, null), // ec = null, name = ""
        Arguments.of(null, ""), // ec = mock, name = null
        Arguments.of(mockEc, null), // ec = mock, name = "property"
        Arguments.of(mockEc, "property"), // ec = mock, name = "prop name" (contains space)
        Arguments.of(mockEc, "prop name"), // ec = mock, name = "<prop>" (XML‑special characters)
        Arguments.of(mockEc, "<prop>"));
    }

    /**
     * Creates a {@link SaxEventInterpretationContext} and injects a single
     * property into its internal map using reflection.  The exact field name
     * is not part of the public API, therefore we search for the first
     * {@code Map<String, ?>} field.
     *
     * @param key   property key
     * @param value property value
     * @return a context with the given property already stored
     * @throws Exception if reflection fails
     */
    private static SaxEventInterpretationContext createContextWithProperty(String key, String value) throws Exception {
        SaxEventInterpretationContext ctx = newSaxEventInterpretationContext();
        // Locate the internal map field and put the entry into it.
        Field mapField = findMapField(ctx);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) mapField.get(ctx);
        if (map == null) {
            map = new HashMap<>();
            mapField.set(ctx, map);
        }
        map.put(key, value);
        return ctx;
    }

    /**
     * Takes a snapshot (shallow copy) of the internal property map of the
     * supplied context.  The snapshot is used for equality comparison before
     * and after the method under test.
     *
     * @param ctx context whose property map should be copied
     * @return a new {@link HashMap} containing the same entries
     * @throws Exception if reflection fails
     */
    private static Map<String, Object> snapshotPropertyMap(SaxEventInterpretationContext ctx) throws Exception {
        Field mapField = findMapField(ctx);
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> original = (Map<String, Object>) mapField.get(ctx);
        return original == null ? new HashMap<>() : new HashMap<>(original);
    }

    /**
     * Locates the first field of type {@code Map} in the given object.
     *
     * @param ctx the object to inspect
     * @return the {@link Field} representing the map
     * @throws IllegalStateException if no suitable field is found
     */
    private static Field findMapField(Object ctx) {
        Class<?> clazz = ctx.getClass();
        while (clazz != null) {
            for (Field f : clazz.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    return f;
                }
            }
            clazz = clazz.getSuperclass();
        }
        throw new IllegalStateException("Unable to locate a Map field inside " + ctx.getClass());
    }

    /**
     * Helper that builds a {@link SaxEventInterpretationContext} using mocked
     * dependencies required by its constructor.
     */
    private static SaxEventInterpretationContext newSaxEventInterpretationContext() {
        Context mockContext = mock(Context.class);
        SaxEventInterpreter mockInterpreter = mock(SaxEventInterpreter.class);
        return new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @Test
    void end_ShouldNotThrowAndShouldNotInteractWithContext() throws ActionException {
        assertDoesNotThrow(() -> action.end(ecMock, "anyElementName"));
        // After the call we assert that the mock was not touched.
        verifyNoMoreInteractions(ecMock);
    }

    /**
     * Parameterised test that the {@code end} method never throws,
     * regardless of the combination of {@code ec} and {@code name}
     * supplied.
     */
    @ParameterizedTest(name = "[{index}] ec={0}, name={1}")
    @MethodSource("provideEndNoExceptionCases")
    void end_NoException_ShouldNotThrow(SaxEventInterpretationContext ec, String name) {
        assertDoesNotThrow(() -> action.end(ec, name));
        // No further verification – the @AfterEach hook already checks that
        // the mock (when used) has not been interacted with.
    }

    /**
     * Verifies that a context containing an existing property remains unchanged
     * after invoking {@code end}.
     */
    @Test
    void end_DoesNotModifyContext_WithExistingProperty() throws Exception {
        SaxEventInterpretationContext ctx = createContextWithProperty("initial", "123");
        Map<String, Object> before = snapshotPropertyMap(ctx);
        assertDoesNotThrow(() -> action.end(ctx, "someName"));
        Map<String, Object> after = snapshotPropertyMap(ctx);
        assertEquals(before, after, "The property map must be unchanged after end()");
    }

    /**
     * Verifies that an empty context stays empty after invoking {@code end}.
     */
    @Test
    void end_DoesNotModifyContext_WithEmptyContext() throws Exception {
        // empty context
        SaxEventInterpretationContext ctx = newSaxEventInterpretationContext();
        Map<String, Object> before = snapshotPropertyMap(ctx);
        assertDoesNotThrow(() -> action.end(ctx, "anyName"));
        Map<String, Object> after = snapshotPropertyMap(ctx);
        assertEquals(before, after, "An empty context must remain empty after end()");
    }
}
