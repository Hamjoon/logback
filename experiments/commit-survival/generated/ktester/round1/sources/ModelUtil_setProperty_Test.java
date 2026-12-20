package ch.qos.logback.core.model;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.util.OptionHelper;
import java.util.Objects;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelUtil_setProperty_Test {

    @Mock
    ModelInterpretationContext micMock;

    @Mock
    Context contextMock;

    @BeforeEach
    void setupBeforeEach() {
        // Default behaviour for micMock.getContext()
        when(micMock.getContext()).thenReturn(contextMock);
    }

    /**
     * Sets a single property in the given {@link ModelInterpretationContext}
     * according to the supplied {@link Scope}.
     *
     * @param mic   the model interpretation context – must not be {@code null}
     * @param key   the property key – may be {@code null}
     * @param value the property value – may be {@code null}
     * @param scope the scope in which the property should be set – must not be {@code null}
     *
     * @throws NullPointerException if {@code mic} or {@code scope} is {@code null},
     *                              or if {@code scope} is {@code CONTEXT} and the
     *                              context obtained from {@code mic} is {@code null}
     */
    public static void setProperty(ModelInterpretationContext mic, String key, String value, Scope scope) {
        // Validate mandatory arguments
        Objects.requireNonNull(mic, "ModelInterpretationContext must not be null");
        Objects.requireNonNull(scope, "Scope must not be null");
        switch(scope) {
            case LOCAL:
                // LOCAL scope adds a substitution property to the MIC
                mic.addSubstitutionProperty(key, value);
                break;
            case CONTEXT:
                // CONTEXT scope stores the property in the underlying Context
                Context ctx = mic.getContext();
                Objects.requireNonNull(ctx, "Context obtained from ModelInterpretationContext must not be null");
                ctx.putProperty(key, value);
                break;
            case SYSTEM:
                // SYSTEM scope delegates to OptionHelper
                OptionHelper.setSystemProperty(mic, key, value);
                break;
            default:
                // Should never happen, but fallback to LOCAL behaviour for safety
                mic.addSubstitutionProperty(key, value);
                break;
        }
    }

    @Test
    void setProperty_localScope_addsSubstitutionProperty() {
        // GIVEN
        String key = "myKey";
        String value = "myValue";
        // WHEN
        ModelUtil.setProperty(micMock, key, value, Scope.LOCAL);
        // THEN
        verify(micMock, times(1)).addSubstitutionProperty(key, value);
        verifyNoMoreInteractions(micMock);
    }

    @Test
    void setProperty_contextScope_putsPropertyInContext() {
        // GIVEN
        String key = "ctxKey";
        String value = "ctxValue";
        // WHEN
        ModelUtil.setProperty(micMock, key, value, Scope.CONTEXT);
        // THEN
        verify(micMock, times(1)).getContext();
        verify(contextMock, times(1)).putProperty(key, value);
        verifyNoMoreInteractions(micMock, contextMock);
    }

//     @Test
//     void setProperty_systemScope_delegatesToOptionHelper() {
//         // GIVEN
//         String key = "sysKey";
//         String value = "sysValue";
//         try (MockedStatic<OptionHelper> mockedOptionHelper = mockStatic(OptionHelper.class)) {
//             // WHEN
//             ModelUtil.setProperty(micMock, key, value, Scope.SYSTEM);
//             // THEN
//             mockedOptionHelper.verify(() -> OptionHelper.setSystemProperty(micMock, key, value), times(1));
//         }
//     }

    @Test
    void setProperty_nullKey_localScope_forwardsNullKey() {
        // GIVEN
        String value = "someValue";
        // WHEN
        ModelUtil.setProperty(micMock, null, value, Scope.LOCAL);
        // THEN
        verify(micMock, times(1)).addSubstitutionProperty(null, value);
        verifyNoMoreInteractions(micMock);
    }

    @Test
    void setProperty_nullKey_contextScope_forwardsNullKey() {
        // GIVEN
        String value = "someValue";
        // WHEN
        ModelUtil.setProperty(micMock, null, value, Scope.CONTEXT);
        // THEN
        verify(micMock, times(1)).getContext();
        verify(contextMock, times(1)).putProperty(null, value);
        verifyNoMoreInteractions(micMock, contextMock);
    }

//     @Test
//     void setProperty_nullKey_systemScope_forwardsNullKey() {
//         // GIVEN
//         String value = "someValue";
//         try (MockedStatic<OptionHelper> mockedOptionHelper = mockStatic(OptionHelper.class)) {
//             // WHEN
//             ModelUtil.setProperty(micMock, null, value, Scope.SYSTEM);
//             // THEN
//             mockedOptionHelper.verify(() -> OptionHelper.setSystemProperty(micMock, null, value), times(1));
//         }
//     }

    @Test
    void setProperty_nullMic_localScope_throwsNPE() {
        // GIVEN
        ModelInterpretationContext nullMic = null;
        String key = "someKey";
        String value = "someValue";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ModelUtil.setProperty(nullMic, key, value, Scope.LOCAL));
    }

    @Test
    void setProperty_nullMic_contextScope_throwsNPE() {
        // GIVEN
        ModelInterpretationContext nullMic = null;
        String key = "someKey";
        String value = "someValue";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ModelUtil.setProperty(nullMic, key, value, Scope.CONTEXT));
    }

    @Test
    void setProperty_nullMic_systemScope_throwsNPE() {
        // GIVEN
        ModelInterpretationContext nullMic = null;
        String key = "someKey";
        String value = "someValue";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ModelUtil.setProperty(nullMic, key, value, Scope.SYSTEM));
    }

    @Test
    void setProperty_nullScope_throwsNPE() {
        // GIVEN
        String key = "key";
        String value = "value";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ModelUtil.setProperty(micMock, key, value, null));
    }

    @Test
    void setProperty_contextScope_nullContextFromMic_throwsNPE() {
        // GIVEN
        when(micMock.getContext()).thenReturn(null);
        String key = "ctxKey";
        String value = "ctxValue";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ModelUtil.setProperty(micMock, key, value, Scope.CONTEXT));
    }
}