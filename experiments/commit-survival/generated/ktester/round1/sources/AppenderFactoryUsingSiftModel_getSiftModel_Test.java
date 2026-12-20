package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.joran.spi.JoranException;

@ExtendWith(MockitoExtension.class)
class AppenderFactoryUsingSiftModel_getSiftModel_Test {

    @Mock
    ModelInterpretationContext parentMic;

    @Mock
    Context context;

    @Mock
    Model originalModel;

    @Mock
    Model duplicatedModel;

    @Mock
    Model // the model we pass to the constructor
    suppliedModel;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor reads the context from the ModelInterpretationContext,
        // so we need to stub that call.
        when(parentMic.getContext()).thenReturn(context);
        // The constructor reads the Context from the ModelInterpretationContext.
        when(parentMic.getContext()).thenReturn(context);
    }

    @Test
    void getSiftModel_returnsDuplicatedModel() {
        // Arrange – mock the static Model.duplicate(...) call.
        try (MockedStatic<Model> mockedModel = mockStatic(Model.class)) {
            mockedModel.when(() -> Model.duplicate(originalModel)).thenReturn(duplicatedModel);
            // Act – create the factory and retrieve the sift model.
            AppenderFactoryUsingSiftModel<Object> factory = new AppenderFactoryUsingSiftModel<>(parentMic, originalModel, "discriminatingKey");
            Model result = factory.getSiftModel();
            // Assert – the returned model must be the one produced by Model.duplicate.
            assertSame(duplicatedModel, result, "getSiftModel() should return the duplicated model instance");
        }
    }

    /* --------------------------------------------------------------
     *  1. Basic contract – the getter returns the model that the factory
     *     was created with (after the internal duplication step).
     * -------------------------------------------------------------- */
    @Test
    void getSiftModel_returnsModelSuppliedToConstructor() {
        // Arrange – mock the static duplication to return a known instance.
        try (MockedStatic<Model> mocked = mockStatic(Model.class)) {
            mocked.when(() -> Model.duplicate(suppliedModel)).thenReturn(duplicatedModel);
            // Act – create the factory and invoke the getter.
            AppenderFactoryUsingSiftModel<Object> factory = new AppenderFactoryUsingSiftModel<>(parentMic, suppliedModel, "discriminatingKey");
            Model result = factory.getSiftModel();
            // Assert – the getter must return the duplicated model (the one we stubbed).
            assertSame(duplicatedModel, result, "getSiftModel() should return the Model instance produced by Model.duplicate");
        }
    }

    @Test
    void getSiftModel_returnsNullWhenConstructedWithNullModel() {
        // Arrange – duplicate(null) should simply return null.
        try (MockedStatic<Model> mocked = mockStatic(Model.class)) {
            mocked.when(() -> Model.duplicate(null)).thenReturn(null);
            // Act – construct the factory with a null model.
            AppenderFactoryUsingSiftModel<Object> factory = new AppenderFactoryUsingSiftModel<>(parentMic, null, "key");
            // Assert – the getter must return null and must not throw.
            assertNull(factory.getSiftModel(), "When the factory is constructed with a null Model, getSiftModel() must return null");
        }
    }

    /* --------------------------------------------------------------
     *  2. The getter must keep returning the original (duplicated) model
     *     after other public operations are performed.
     * -------------------------------------------------------------- */
    @Test
    void getSiftModel_stillReturnsSameModel_afterBuildAppender() throws JoranException {
        // Arrange – duplicate the supplied model to a known instance.
        try (MockedStatic<Model> mocked = mockStatic(Model.class)) {
            mocked.when(() -> Model.duplicate(suppliedModel)).thenReturn(duplicatedModel);
            AppenderFactoryUsingSiftModel<Object> realFactory = new AppenderFactoryUsingSiftModel<>(parentMic, suppliedModel, "key");
            // Spy the factory so we can stub the heavy buildAppender method.
            @SuppressWarnings("unchecked")
            AppenderFactoryUsingSiftModel<Object> factorySpy = spy(realFactory);
            // Stub buildAppender to return a mock Appender without executing real logic.
            @SuppressWarnings("unchecked")
            Appender<Object> dummyAppender = mock(Appender.class);
            doReturn(dummyAppender).when(factorySpy).buildAppender(any(Context.class), anyString());
            // Act – invoke the (stubbed) buildAppender and then the getter.
            factorySpy.buildAppender(context, "someValue");
            Model afterBuild = factorySpy.getSiftModel();
            // Assert – the model reference must be unchanged.
            assertSame(duplicatedModel, afterBuild, "getSiftModel() must still return the original duplicated model after buildAppender()");
        }
    }

    @Test
    void getSiftModel_stillReturnsSameModel_afterGetSiftingModelProcessor() {
        // Arrange – duplicate the supplied model to a known instance.
        try (MockedStatic<Model> mocked = mockStatic(Model.class)) {
            mocked.when(() -> Model.duplicate(suppliedModel)).thenReturn(duplicatedModel);
            AppenderFactoryUsingSiftModel<Object> realFactory = new AppenderFactoryUsingSiftModel<>(parentMic, suppliedModel, "key");
            // Spy the factory to stub getSiftingModelProcessor (which may involve complex setup).
            @SuppressWarnings("unchecked")
            AppenderFactoryUsingSiftModel<Object> factorySpy = spy(realFactory);
            // Stub getSiftingModelProcessor to return a mock processor.
            SiftProcessor<Object> dummyProcessor = mock(SiftProcessor.class);
            doReturn(dummyProcessor).when(factorySpy).getSiftingModelProcessor(anyString());
            // Act – invoke the (stubbed) processor method and then the getter.
            factorySpy.getSiftingModelProcessor("anyValue");
            Model afterProcessor = factorySpy.getSiftModel();
            // Assert – the model reference must still be the duplicated one.
            assertSame(duplicatedModel, afterProcessor, "getSiftModel() must still return the original duplicated model after getSiftingModelProcessor()");
        }
    }
}