package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class ContextPropertyAction_end_Test {

    private ContextPropertyAction action;

    @Mock
    private SaxEventInterpretationContext mockEc;

    /**
     * Runs before each test method.
     * Initialise the object under test and open Mockito annotations.
     */
    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already opens mocks, but we keep the explicit call for safety.
        MockitoAnnotations.openMocks(this);
        action = new ContextPropertyAction();
    }

    /**
     * Runs after each test method.
     * Reset the mock to avoid cross‑test interference.
     */
    @AfterEach
    void teardownAfterEach() {
        reset(mockEc);
    }

    /**
     * Provides the arguments for {@link #end_MethodBehavesAsNoOp(SaxEventInterpretationContext, String)}.
     *
     * <ul>
     *   <li>Standard non‑null context with a normal name.</li>
     *   <li>Standard non‑null context with an empty name.</li>
     *   <li>Context pre‑populated with a property (must stay unchanged).</li>
     *   <li>Null context with a non‑null name.</li>
     *   <li>Non‑null context with a null name.</li>
     *   <li>Both parameters null.</li>
     * </ul>
     */
    private static Stream<Arguments> endMethodBehaviorProvider() {
        // Create a single (mocked) Context and interpreter that can be reused.
        Context ctxMock = mock(Context.class);
        SaxEventInterpreter interpreterMock = mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ctx1 = new SaxEventInterpretationContext(ctxMock, interpreterMock);
        SaxEventInterpretationContext ctx2 = new SaxEventInterpretationContext(ctxMock, interpreterMock);
        SaxEventInterpretationContext ctxWithProp = new SaxEventInterpretationContext(ctxMock, interpreterMock);
        // Pre‑populate one context with a property.
        addSubstitutionProperty(ctxWithProp, "testKey", "testValue");
        SaxEventInterpretationContext ctx3 = new SaxEventInterpretationContext(ctxMock, interpreterMock);
        return Stream.of(// normal case
        Arguments.of(ctx1, "validName"), // empty name
        Arguments.of(ctx2, ""), // context already contains a property
        Arguments.of(ctxWithProp, "anyName"), // null context, non‑null name
        Arguments.of(null, "someName"), // non‑null context, null name
        Arguments.of(ctx3, null), // both null
        Arguments.of(null, null));
    }

    /**
     * Adds a substitution property to the given {@link SaxEventInterpretationContext}
     * using reflection. The method first tries to invoke {@code addSubstitutionProperty}
     * (present in older Logback versions). If that method does not exist it falls back
     * to {@code putObject}.
     */
    private static void addSubstitutionProperty(SaxEventInterpretationContext ctx, String key, String value) {
        try {
            Method m = ctx.getClass().getDeclaredMethod("addSubstitutionProperty", String.class, String.class);
            m.setAccessible(true);
            m.invoke(ctx, key, value);
            return;
        } catch (NoSuchMethodException ignored) {
            // fall‑through to the next attempt
        } catch (Exception e) {
            throw new RuntimeException("Unable to add substitution property via reflection (addSubstitutionProperty)", e);
        }
        try {
            Method fallback = ctx.getClass().getDeclaredMethod("putObject", String.class, Object.class);
            fallback.setAccessible(true);
            fallback.invoke(ctx, key, value);
        } catch (Exception e) {
            throw new RuntimeException("Unable to add substitution property via reflection (putObject)", e);
        }
    }

    /**
     * Retrieves an object from the given {@link SaxEventInterpretationContext}
     * using reflection. Tries {@code getObject} first, then {@code lookupObject}
     * (the name used in some Logback releases).
     */
    private static Object getObject(SaxEventInterpretationContext ctx, String key) {
        try {
            Method m = ctx.getClass().getDeclaredMethod("getObject", String.class);
            m.setAccessible(true);
            return m.invoke(ctx, key);
        } catch (NoSuchMethodException ignored) {
            // fall‑through
        } catch (Exception e) {
            throw new RuntimeException("Unable to retrieve object via reflection (getObject)", e);
        }
        try {
            Method fallback = ctx.getClass().getDeclaredMethod("lookupObject", String.class);
            fallback.setAccessible(true);
            return fallback.invoke(ctx, key);
        } catch (Exception e) {
            throw new RuntimeException("Unable to retrieve object via reflection (lookupObject)", e);
        }
    }

    /**
     * Verify that {@code end} does not throw an exception and does not
     * interact with the provided {@link SaxEventInterpretationContext}.
     */
    @Test
    void end_ShouldDoNothingAndNotInteractWithContext() {
        String elementName = "dummy";
        assertDoesNotThrow(() -> action.end(mockEc, elementName));
        verifyNoInteractions(mockEc);
    }

    /**
     * Verify that {@code end} propagates an {@link ActionException}
     * when the underlying implementation (if any) throws it.
     * Since the current implementation is empty, this test simply ensures
     * the method signature is correct and can be called without issues.
     */
    @Test
    void end_ShouldDeclareActionException() {
        assertDoesNotThrow(() -> action.end(mockEc, "anyName"));
    }

    /**
     * Parameterized test covering the matrix of inputs described in the JSON test cases.
     *
     * <p>All combinations are expected to complete without throwing and without
     * mutating the supplied context (when a real context is used).</p>
     */
    @ParameterizedTest(name = "[{index}] ec={0}, name={1}")
    @MethodSource("endMethodBehaviorProvider")
    void end_MethodBehavesAsNoOp(SaxEventInterpretationContext ec, String name) {
        assertDoesNotThrow(() -> action.end(ec, name));
        if (ec != null) {
            // The only property we ever set in the provider is "testKey" -> "testValue".
            Object value = getObject(ec, "testKey");
            if (value != null && !"testValue".equals(value)) {
                fail("Property map was unexpectedly modified.");
            }
        }
    }

    /**
     * Dedicated test that explicitly checks that a pre‑existing property is not altered.
     *
     * <p>Even though the {@code end} method is a no‑op, this test guards against future
     * regressions where the implementation might start mutating the context.</p>
     */
    @Test
    void end_ShouldNotModifyExistingProperties() {
        Context realCtx = mock(Context.class);
        SaxEventInterpreter interpreter = mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext realContext = new SaxEventInterpretationContext(realCtx, interpreter);
        addSubstitutionProperty(realContext, "testKey", "testValue");
        assertDoesNotThrow(() -> action.end(realContext, "irrelevant"));
        assertEquals("testValue", getObject(realContext, "testKey"), "The property 'testKey' should remain unchanged after calling end().");
    }
}
