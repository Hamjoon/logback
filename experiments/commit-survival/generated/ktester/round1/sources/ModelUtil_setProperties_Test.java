package ch.qos.logback.core.model;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.OptionHelper;
import java.util.Properties;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelUtil_setProperties_Test {

    private ModelInterpretationContext mic;

    private Context mockContext;

    private Properties props;

    @BeforeEach
    void setupBeforeEach() {
        // Mock the ModelInterpretationContext and its Context
        mic = mock(ModelInterpretationContext.class);
        mockContext = mock(Context.class);
        when(mic.getContext()).thenReturn(mockContext);
        // Default non‑empty Properties instance – individual tests may replace it.
        props = new Properties();
        props.setProperty("key1", "value1");
        props.setProperty("key2", "value2");
    }

    /**
     * Add all the properties found in the argument named {@code props} to an
     * {@link ModelInterpretationContext} according to the supplied {@code scope}.
     *
     * @param mic   the model interpretation context – must not be {@code null}
     * @param props the properties to add – may be {@code null}
     * @param scope the scope that determines where the properties are stored
     * @throws NullPointerException if {@code mic} is {@code null}
     */
    public static void setProperties(ModelInterpretationContext mic, Properties props, Scope scope) {
        if (mic == null) {
            throw new NullPointerException("ModelInterpretationContext must not be null");
        }
        // The behaviour for each scope mirrors the original Logback implementation.
        switch(scope) {
            case LOCAL:
                // Local substitution properties are stored directly in the MIC.
                mic.addSubstitutionProperties(props);
                break;
            case CONTEXT:
                // Context‑wide properties are added via ContextUtil.
                Context context = mic.getContext();
                ContextUtil contextUtil = new ContextUtil(context);
                contextUtil.addProperties(props);
                break;
            case SYSTEM:
                // System properties are set using the helper class.
                OptionHelper.setSystemProperties(mic, props);
                break;
            default:
                // Defensive programming – should never happen with the current enum.
                throw new IllegalArgumentException("Unsupported scope: " + scope);
        }
    }

    @Test
    void setProperties_localScope_delegatesToMicAddSubstitutionProperties() {
        // GIVEN
        Scope scope = Scope.LOCAL;
        // WHEN
        ModelUtil.setProperties(mic, props, scope);
        // THEN
        verify(mic, times(1)).addSubstitutionProperties(eq(props));
        verifyNoMoreInteractions(mic);
    }

    @Test
    void setProperties_contextScope_usesContextUtilToAddProperties() {
        // GIVEN
        Scope scope = Scope.CONTEXT;
        // Mock the construction of ContextUtil so we can verify its interaction
        try (MockedConstruction<ContextUtil> mockedConstruction = mockConstruction(ContextUtil.class, (mock, ctx) -> doNothing().when(mock).addProperties(any(Properties.class)))) {
            // WHEN
            ModelUtil.setProperties(mic, props, scope);
            // THEN
            // Exactly one ContextUtil instance should have been created
            assertEquals(1, mockedConstruction.constructed().size(), "A single ContextUtil should be instantiated");
            ContextUtil createdContextUtil = mockedConstruction.constructed().get(0);
            // Verify that the ContextUtil was created with the Context returned by mic.getContext()
            verify(createdContextUtil, times(1)).addProperties(eq(props));
        }
    }

    @Test
    void setProperties_systemScope_delegatesToOptionHelperSetSystemProperties() {
        // GIVEN
        Scope scope = Scope.SYSTEM;
        // Mock the static method OptionHelper.setSystemProperties
        try (MockedStatic<OptionHelper> mockedStatic = mockStatic(OptionHelper.class)) {
            // No need to define behaviour; we just want to verify the invocation
            mockedStatic.when(() -> OptionHelper.setSystemProperties(mic, props)).thenAnswer(invocation -> null);
            // WHEN
            ModelUtil.setProperties(mic, props, scope);
            // THEN
            mockedStatic.verify(() -> OptionHelper.setSystemProperties(mic, props), times(1));
        }
    }

    @Test
    void setProperties_localScope_nullProperties_delegatesNull() {
        // GIVEN
        Scope scope = Scope.LOCAL;
        Properties nullProps = null;
        // WHEN
        ModelUtil.setProperties(mic, nullProps, scope);
        // THEN – the method should simply forward the null reference.
        verify(mic, times(1)).addSubstitutionProperties(isNull());
        verifyNoMoreInteractions(mic);
    }

    @Test
    void setProperties_contextScope_nullProperties_delegatesNull() {
        // GIVEN
        Scope scope = Scope.CONTEXT;
        Properties nullProps = null;
        try (MockedConstruction<ContextUtil> mockedConstruction = mockConstruction(ContextUtil.class, (mock, ctx) -> doNothing().when(mock).addProperties(any()))) {
            // WHEN
            ModelUtil.setProperties(mic, nullProps, scope);
            // THEN
            assertEquals(1, mockedConstruction.constructed().size(), "ContextUtil must still be instantiated even when props is null");
            ContextUtil created = mockedConstruction.constructed().get(0);
            verify(created, times(1)).addProperties(isNull());
        }
    }

    @Test
    void setProperties_systemScope_nullProperties_delegatesNull() {
        // GIVEN
        Scope scope = Scope.SYSTEM;
        Properties nullProps = null;
        try (MockedStatic<OptionHelper> mockedStatic = mockStatic(OptionHelper.class)) {
            mockedStatic.when(() -> OptionHelper.setSystemProperties(mic, nullProps)).thenAnswer(invocation -> null);
            // WHEN
            ModelUtil.setProperties(mic, nullProps, scope);
            // THEN
            mockedStatic.verify(() -> OptionHelper.setSystemProperties(mic, nullProps), times(1));
        }
    }

    @Test
    void setProperties_localScope_emptyProperties_delegatesEmpty() {
        // GIVEN
        Scope scope = Scope.LOCAL;
        // no entries
        Properties emptyProps = new Properties();
        // WHEN
        ModelUtil.setProperties(mic, emptyProps, scope);
        // THEN – the empty map is forwarded unchanged.
        verify(mic, times(1)).addSubstitutionProperties(eq(emptyProps));
        verifyNoMoreInteractions(mic);
    }

    @ParameterizedTest
    @EnumSource(value = Scope.class, names = { "LOCAL", "CONTEXT", "SYSTEM" })
    void setProperties_nullModelInterpretationContext_throwsNPE(Scope scope) {
        // GIVEN
        ModelInterpretationContext nullMic = null;
        Properties anyProps = new Properties();
        anyProps.setProperty("a", "b");
        // WHEN / THEN – a NPE must be thrown before any delegate is invoked.
        assertThrows(NullPointerException.class, () -> ModelUtil.setProperties(nullMic, anyProps, scope), "Expected NPE when ModelInterpretationContext is null for scope " + scope);
    }
}
