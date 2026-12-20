package ch.qos.logback.core.model;

import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.util.Properties;

public class ModelUtil_setProperties_3_SBTest {

    @Test
    public void testSetProperties() {
        // common test data
        Properties props = new Properties();
        props.setProperty("testKey", "testValue");

        // --------------------------------------------------------------------
        // LOCAL scope – should delegate to ic.addSubstitutionProperties(...)
        // --------------------------------------------------------------------
        ModelInterpretationContext icMock = Mockito.mock(ModelInterpretationContext.class);
        ModelUtil.setProperties(icMock, props, Scope.LOCAL);
        Mockito.verify(icMock, Mockito.times(1)).addSubstitutionProperties(props);

        // --------------------------------------------------------------------
        // CONTEXT scope – should create a ContextUtil and call addProperties(...)
        // --------------------------------------------------------------------
        // reset the mock to avoid previous interaction interference
        Mockito.reset(icMock);
        Context contextMock = Mockito.mock(Context.class);
        Mockito.when(icMock.getContext()).thenReturn(contextMock);

        try (MockedConstruction<ContextUtil> mockedCU = Mockito.mockConstruction(
                ContextUtil.class,
                (mock, ctx) -> {
                    // no extra stubbing needed; we just want to verify the call later
                })) {

            ModelUtil.setProperties(icMock, props, Scope.CONTEXT);

            // exactly one ContextUtil should have been constructed
            assertThat(mockedCU.constructed(), hasSize(1));
            ContextUtil cuInstance = mockedCU.constructed().get(0);
            Mockito.verify(cuInstance, Mockito.times(1)).addProperties(props);
        }

        // --------------------------------------------------------------------
        // SYSTEM scope – should delegate to OptionHelper.setSystemProperties(...)
        // --------------------------------------------------------------------
        try (MockedStatic<OptionHelper> mockedOption = Mockito.mockStatic(OptionHelper.class)) {
            ModelUtil.setProperties(icMock, props, Scope.SYSTEM);
            mockedOption.verify(() -> OptionHelper.setSystemProperties(icMock, props), Mockito.times(1));
        }
    }
}
