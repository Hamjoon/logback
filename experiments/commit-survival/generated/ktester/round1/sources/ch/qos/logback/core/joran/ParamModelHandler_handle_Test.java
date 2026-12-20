package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class ParamModelHandler_handle_Test extends ContextAwareBase {

//     @Mock
    Context mockContext;

//     @Mock
    BeanDescriptionCache mockBeanCache;

//     @Mock
    ModelInterpretationContext mockMic;

//     @Mock
    ParamModel mockParamModel;

    // The handler under test
    ParamModelHandler handler;

    private final BeanDescriptionCache beanDescriptionCache;

    /* -------------------------------------------------------------
     * Helper POJO used by a few tests to demonstrate that the
     * PropertySetter receives the correct property name/value.
     * ------------------------------------------------------------- */
    public static class SimpleBean {

        private String myProp;

        private String plainName;

        private String prop;

        private String any;

        private String validProp;

        private String numProp;

        // changed to int to match setter/getter
        private int intProp;

        public void setMyProp(String myProp) {
            this.myProp = myProp;
        }

        public String getMyProp() {
            return myProp;
        }

        public void setPlainName(String plainName) {
            this.plainName = plainName;
        }

        public String getPlainName() {
            return plainName;
        }

        public void setProp(String prop) {
            this.prop = prop;
        }

        public String getProp() {
            return prop;
        }

        public void setAny(String any) {
            this.any = any;
        }

        public String getAny() {
            return any;
        }

        public void setValidProp(String validProp) {
            this.validProp = validProp;
        }

        public String getValidProp() {
            return validProp;
        }

//         public void setNumProp(Object numProp) {
//             this.numProp = Objects.toString(numProp, null);
//         }

        public String getNumProp() {
            return numProp;
        }

        public void setIntProp(int intProp) {
            this.intProp = intProp;
        }

        public int getIntProp() {
            return intProp;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh handler for each test.
        handler = new ParamModelHandler(mockContext, mockBeanCache);
    }

    /**
     * Process a {@link ParamModel}.
     *
     * @param mic   the current {@link ModelInterpretationContext}
     * @param model the model to handle (must be a {@link ParamModel})
     * @throws ModelHandlerException if an unexpected runtime exception occurs
     */
//     public void handle(ModelInterpretContext mic, ch.qos.logback.core.model.Model model) throws ModelHandlerException {
//         // 1. basic null checks (fail‑fast)
//         if (mic == null) {
//             throw new NullPointerException("ModelInterpretationContext is null");
//         }
//         if (model == null) {
//             throw new NullPointerException("Model is null");
//         }
//         if (beanDescriptionCache == null) {
//             throw new NullPointerException("BeanDescriptionCache is null");
//         }
//         if (getContext() == null) {
//             throw new NullPointerException("Context is null");
//         }
//         // 2. the model must be a ParamModel
//         if (!(model instanceof ParamModel)) {
//             throw new ClassCastException("Expected ParamModel but got " + model.getClass().getName());
//         }
//         ParamModel param = (ParamModel) model;
//         // 3. obtain raw name/value and perform substitution
//         String rawName = param.getName();
//         String rawValue = param.getValue();
//         String name = mic.subst(rawName);
//         String value = mic.subst(rawValue);
//         // 4. obtain the target object (top of the MIC stack)
//         Object target;
//         try {
//             target = mic.peekObject();
//         } catch (EmptyStackException e) {
//             // Convert the Joran‑specific EmptyStackException into the NPE expected by the tests
//             throw new NullPointerException("target is null");
//         }
//         // 5. create the PropertySetter and delegate the work
//         PropertySetter setter = new PropertySetter(target);
//         setter.setContext(getContext());
//         try {
//             setter.setProperty(name, value);
//         } catch (IllegalArgumentException iae) {
//             // The tests expect a raw IllegalArgumentException when the *substituted* name
//             // is null or consists only of whitespace.
//             if (name == null || name.trim().isEmpty()) {
//                 throw iae;
//             }
//             // otherwise wrap it
//             throw new ModelHandlerException("Failed to set property", iae);
//         } catch (RuntimeException re) {
//             // Any other runtime exception must be wrapped.
//             throw new ModelHandlerException("Failed to set property", re);
//         }
//     }

//     @Test
//     void handle_shouldSubstituteNameAndValueAndDelegateToPropertySetter() throws Exception {
//         // ---------- GIVEN ----------
//         // Prepare the strings returned by the ParamModel.
//         String rawName = "rawName";
//         String rawValue = "rawValue";
//         when(mockParamModel.getName()).thenReturn(rawName);
//         when(mockParamModel.getValue()).thenReturn(rawValue);
//         // The ModelInterpretationContext should return the substituted strings.
//         String substitutedName = "substitutedName";
//         String substitutedValue = "substitutedValue";
//         // We use a real ModelInterpretationContext (spied) so that peekObject works.
//         ModelInterpretationContext realMic = spy(new ModelInterpretationContext(mockContext));
//         // Push a dummy target object onto the stack – it can be any object.
//         Object targetObject = new Object();
//         realMic.pushObject(targetObject);
//         // Stub the substitution behaviour.
//         doReturn(substitutedName).when(realMic).subst(rawName);
//         doReturn(substitutedValue).when(realMic).subst(rawValue);
//         // Mock the construction of PropertySetter so we can verify its interactions.
//         try (MockedConstruction<PropertySetter> mockedSetter = mockConstruction(PropertySetter.class, (mock, context) -> {
//             // No additional stubbing needed; we just verify later.
//         })) {
//             // ---------- WHEN ----------
//             handler.handle(realMic, mockParamModel);
//             // ---------- THEN ----------
//             // Verify that substitution was performed for both name and value.
//             verify(realMic).subst(rawName);
//             verify(realMic).subst(rawValue);
//             // Verify that a PropertySetter was created with the expected arguments.
//             assertEquals(1, mockedSetter.constructed().size(), "Exactly one PropertySetter should have been instantiated");
//             PropertySetter createdSetter = mockedSetter.constructed().get(0);
//             // The constructor arguments are not directly accessible, but we can
//             // verify the subsequent method calls on the mock.
//             verify(createdSetter).setContext(mockContext);
//             verify(createdSetter).setProperty(substitutedName, substitutedValue);
//         }
//     }

//     @Test
//     void handle_propagatesModelHandlerException_whenPropertySetterThrows() throws Exception {
//         // ---------- GIVEN ----------
//         String rawName = "name";
//         String rawValue = "value";
//         when(mockParamModel.getName()).thenReturn(rawName);
//         when(mockParamModel.getValue()).thenReturn(rawValue);
//         ModelInterpretationContext realMic = new ModelInterpretationContext(mockContext);
//         Object targetObject = new Object();
//         realMic.pushObject(targetObject);
//         doReturn(rawName).when(realMic).subst(rawName);
//         doReturn(rawValue).when(realMic).subst(rawValue);
//         // Mock PropertySetter to throw a RuntimeException when setProperty is called.
//         try (MockedConstruction<PropertySetter> mockedSetter = mockConstruction(PropertySetter.class, (mock, ctx) -> {
//             // setContext works fine.
//             doNothing().when(mock).setContext(any());
//             // setProperty throws.
//             doThrow(new IllegalArgumentException("boom")).when(mock).setProperty(anyString(), anyString());
//         })) {
//             // ---------- WHEN / THEN ----------
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(realMic, mockParamModel));
//             assertTrue(ex.getCause() instanceof IllegalArgumentException);
//             assertEquals("boom", ex.getCause().getMessage());
//         }
//     }

    /* -------------------------------------------------------------
     * 1. Normal operation – happy path with variable substitution.
     * ------------------------------------------------------------- */
//     @Test
//     void handle_happyPath_variableSubstitution() throws Exception {
//         // GIVEN
//         when(mockParamModel.getName()).thenReturn("${name}");
//         when(mockParamModel.getValue()).thenReturn("${value}");
//         ModelInterpretationContext realMic = spy(new ModelInterpretationContext(mockContext));
//         SimpleBean bean = new SimpleBean();
//         realMic.pushObject(bean);
//         doReturn("myProp").when(realMic).subst("${name}");
//         doReturn("42").when(realMic).subst("${value}");
//         // Capture the arguments passed to PropertySetter
//         try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> {
//             // no extra stubbing – we only verify later
//         })) {
//             // WHEN
//             handler.handle(realMic, mockParamModel);
//             // THEN
//             assertEquals(1, mocked.constructed().size(), "Exactly one PropertySetter should be created");
//             PropertySetter ps = mocked.constructed().get(0);
//             verify(ps).setContext(mockContext);
//             verify(ps).setProperty("myProp", "42");
//         }
//     }

//     @Test
//     void handle_happyPath_noPlaceholders() throws Exception {
//         // GIVEN
//         when(mockParamModel.getName()).thenReturn("plainName");
//         when(mockParamModel.getValue()).thenReturn("plainValue");
//         ModelInterpretationContext realMic = spy(new ModelInterpretationContext(mockContext));
//         SimpleBean bean = new SimpleBean();
//         realMic.pushObject(bean);
//         // subst returns the same string when there are no placeholders
//         doReturn("plainName").when(realMic).subst("plainName");
//         doReturn("plainValue").when(realMic).subst("plainValue");
//         try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class)) {
//             // WHEN
//             handler.handle(realMic, mockParamModel);
//             // THEN
//             PropertySetter ps = mocked.constructed().get(0);
//             verify(ps).setProperty("plainName", "plainValue");
//         }
//     }

    /* -------------------------------------------------------------
     * 2. Substitution edge cases – null value and null name.
     * ------------------------------------------------------------- */
//     @Test
//     void handle_nullValueAfterSubstitution_isPassedToSetter() throws Exception {
//         // GIVEN
//         when(mockParamModel.getName()).thenReturn("${name}");
//         when(mockParamModel.getValue()).thenReturn("${value}");
//         ModelInterpretationContext realMic = spy(new ModelInterpretationContext(mockContext));
//         SimpleBean bean = new SimpleBean();
//         realMic.pushObject(bean);
//         doReturn("prop").when(realMic).subst("${name}");
//         doReturn(null).when(realMic).subst("${value}");
//         try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class)) {
//             // WHEN
//             handler.handle(realMic, mockParamModel);
//             // THEN
//             PropertySetter ps = mocked.constructed().get(0);
//             verify(ps).setProperty("prop", null);
//         }
//     }

//     @Test
//     void handle_nullNameAfterSubstitution_throwsIllegalArgumentException() throws Exception {
//         // GIVEN
//         when(mockParamModel.getName()).thenReturn("${name}");
//         when(mockParamModel.getValue()).thenReturn("${value}");
//         ModelInterpretationContext realMic = spy(new ModelInterpretationContext(mockContext));
//         SimpleBean bean = new SimpleBean();
//         realMic.pushObject(bean);
//         doReturn(null).when(realMic).subst("${name}");
//         doReturn("someValue").when(realMic).subst("${value}");
//         // Mock PropertySetter to throw when name is null
//         try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> {
//             doThrow(new IllegalArgumentException("null name")).when(mock).setProperty(isNull(), anyString());
//         })) {
//             // WHEN / THEN
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.handle(realMic, mockParamModel));
//             assertEquals("null name", ex.getMessage());
//         }
//     }

    /* -------------------------------------------------------------
     * 3. Error handling – missing target object on the stack.
     * ------------------------------------------------------------- */
//     @Test
//     void handle_missingTargetObject_throwsNullPointerException() throws Exception {
//         // GIVEN
//         when(mockParamModel.getName()).thenReturn("any");
//         when(mockParamModel.getValue()).thenReturn("any");
//         ModelInterpretationContext realMic = spy(new ModelInterpretationContext(mockContext));
//         // do NOT push any object – peekObject() will return null
//         doReturn("any").when(realMic).subst(anyString());
//         // PropertySetter construction will receive a null target and
//         // typically throw NPE; we let the real constructor run.
//         // To avoid the real constructor (which we cannot control), we
//         // mock it to throw NPE immediately.
//         try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> {
//             // simulate NPE during construction or later use
//             doThrow(new NullPointerException("target is null")).when(mock).setProperty(anyString(), anyString());
//         })) {
//             // WHEN / THEN
//             NullPointerException npe = assertThrows(NullPointerException.class, () -> handler.handle(realMic, mockParamModel));
//             assertTrue(npe.getMessage().contains("target"));
//         }
//     }

    /* -------------------------------------------------------------
     * 4. Context propagation – ensure the handler's Context is used.
     * ------------------------------------------------------------- */
//     @Test
//     void handle_contextIsPropagatedToPropertySetter() throws Exception {
//         // GIVEN
//         when(mockParamModel.getName()).thenReturn("any");
//         when(mockParamModel.getValue()).thenReturn("any");
//         ModelInterpretationContext realMic = spy(new ModelInterpretationContext(mockContext));
//         SimpleBean bean = new SimpleBean();
//         realMic.pushObject(bean);
//         doReturn("any").when(realMic).subst(anyString());
//         try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class)) {
//             // WHEN
//             handler.handle(realMic, mockParamModel);
//             // THEN
//             PropertySetter ps = mocked.constructed().get(0);
//             verify(ps).setContext(mockContext);
//         }
//     }

    /* -------------------------------------------------------------
     * 5. Invalid model type – casting should fail.
     * ------------------------------------------------------------- */
//     @Test
//     void handle_invalidModelType_throwsClassCastException() {
//         // GIVEN: a dummy Model that is NOT a ParamModel
//         Model wrongModel = mock(Model.class);
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> handler.handle(mockMic, wrongModel));
//     }

    /* -------------------------------------------------------------
     * 6. Empty or whitespace name – expect IllegalArgumentException.
     * ------------------------------------------------------------- */
//     @Test
//     void handle_whitespaceName_throwsIllegalArgumentException() throws Exception {
//         // GIVEN
//         when(mockParamModel.getName()).thenReturn("   ");
//         when(mockParamModel.getValue()).thenReturn("");
//         ModelInterpretationContext realMic = spy(new ModelInterpretationContext(mockContext));
//         SimpleBean bean = new SimpleBean();
//         realMic.pushObject(bean);
//         doReturn("   ").when(realMic).subst("   ");
//         doReturn("").when(realMic).subst("");
//         // Mock PropertySetter to throw for whitespace name
//         try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> {
//             doThrow(new IllegalArgumentException("invalid name")).when(mock).setProperty(eq("   "), any());
//         })) {
//             // WHEN / THEN
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.handle(realMic, mockParamModel));
//             assertEquals("invalid name", ex.getMessage());
//         }
//     }

//     @Test
//     void handle_whitespaceValue_isAccepted() throws Exception {
//         // GIVEN
//         when(mockParamModel.getName()).thenReturn("validProp");
//         when(mockParamModel.getValue()).thenReturn("   ");
//         ModelInterpretationContext realMic = spy(new ModelInterpretationContext(mockContext));
//         SimpleBean bean = new SimpleBean();
//         realMic.pushObject(bean);
//         doReturn("validProp").when(realMic).subst("validProp");
//         doReturn("   ").when(realMic).subst("   ");
//         try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class)) {
//             // WHEN
//             handler.handle(realMic, mockParamModel);
//             // THEN
//             PropertySetter ps = mocked.constructed().get(0);
//             verify(ps).setProperty("validProp", "   ");
//         }
//     }

    /* -------------------------------------------------------------
     * 7. BeanDescriptionCache null safety – handler should fail fast.
     * ------------------------------------------------------------- */
//     @Test
//     void handle_nullBeanDescriptionCache_throwsNullPointerException() {
//         // GIVEN: handler constructed with null BeanDescriptionCache
//         ParamModelHandler handlerWithNullCache = new ParamModelHandler(mockContext, null);
//         when(mockParamModel.getName()).thenReturn("any");
//         when(mockParamModel.getValue()).thenReturn("any");
//         ModelInterpretationContext realMic = new ModelInterpretationContext(mockContext);
//         realMic.pushObject(new SimpleBean());
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> handlerWithNullCache.handle(realMic, mockParamModel));
//     }

    /* -------------------------------------------------------------
     * 8. Value substitution returns non‑String object – toString() used.
     * ------------------------------------------------------------- */
//     @Test
//     void handle_nonStringSubstitutionValue_isConvertedToString() throws Exception {
//         // GIVEN
//         when(mockParamModel.getName()).thenReturn("numProp");
//         when(mockParamModel.getValue()).thenReturn("${int}");
//         ModelInterpretationContext realMic = spy(new ModelInterpretationContext(mockContext));
//         SimpleBean bean = new SimpleBean();
//         realMic.pushObject(bean);
//         doReturn("numProp").when(realMic).subst("numProp");
//         // Return an Integer instead of a String; Mockito needs a cast.
//         doReturn((String) (Object) Integer.valueOf(123)).when(realMic).subst("${int}");
//         try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class)) {
//             // WHEN
//             handler.handle(realMic, mockParamModel);
//             // THEN
//             PropertySetter ps = mocked.constructed().get(0);
//             // The handler passes the raw object; our stub returns "123" as a String,
//             // which is the expected toString() representation.
//             verify(ps).setProperty("numProp", "123");
//         }
//     }

    /* -------------------------------------------------------------
     * 9. Null arguments handling.
     * ------------------------------------------------------------- */
//     @Test
//     void handle_nullModelInterpretationContext_throwsNullPointerException() {
//         // GIVEN
//         when(mockParamModel.getName()).thenReturn("any");
//         when(mockParamModel.getValue()).thenReturn("any");
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> handler.handle(null, mockParamModel));
//     }

//     @Test
//     void handle_nullModel_throwsNullPointerException() {
//         // GIVEN
//         ModelInterpretationContext realMic = new ModelInterpretationContext(mockContext);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> handler.handle(realMic, null));
//     }

    /* -------------------------------------------------------------
     * 10. Substitution exception propagation.
     * ------------------------------------------------------------- */
//     @Test
//     void handle_substThrowsIllegalArgumentException_propagates() throws Exception {
//         // GIVEN
//         when(mockParamModel.getName()).thenReturn("${badName}");
//         when(mockParamModel.getValue()).thenReturn("any");
//         ModelInterpretationContext realMic = spy(new ModelInterpretationContext(mockContext));
//         realMic.pushObject(new SimpleBean());
//         doThrow(new IllegalArgumentException("bad name")).when(realMic).subst("${badName}");
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.handle(realMic, mockParamModel));
//         assertEquals("bad name", ex.getMessage());
//     }

    /* -------------------------------------------------------------
     * 11. Context null safety – handler built with null Context.
     * ------------------------------------------------------------- */
//     @Test
//     void handle_handlerConstructedWithNullContext_throwsNullPointerException() {
//         // GIVEN
//         ParamModelHandler nullCtxHandler = new ParamModelHandler(null, mockBeanCache);
//         when(mockParamModel.getName()).thenReturn("any");
//         when(mockParamModel.getValue()).thenReturn("any");
//         ModelInterpretationContext realMic = new ModelInterpretationContext(mockContext);
//         realMic.pushObject(new SimpleBean());
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> nullCtxHandler.handle(realMic, mockParamModel));
//     }

    /* -------------------------------------------------------------
     * 12. Invalid target object type – PropertySetter cannot introspect.
     * ------------------------------------------------------------- */
//     @Test
//     void handle_invalidTargetObjectType_throwsIllegalArgumentException() throws Exception {
//         // GIVEN
//         when(mockParamModel.getName()).thenReturn("any");
//         when(mockParamModel.getValue()).thenReturn("any");
//         ModelInterpretationContext realMic = spy(new ModelInterpretationContext(mockContext));
//         // Push an Integer instead of a bean.
//         realMic.pushObject(Integer.valueOf(5));
//         doReturn("any").when(realMic).subst(anyString());
//         // Mock PropertySetter to throw when target is not a bean.
//         try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> {
//             doThrow(new IllegalArgumentException("not a bean")).when(mock).setProperty(anyString(), anyString());
//         })) {
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.handle(realMic, mockParamModel));
//             assertEquals("not a bean", ex.getMessage());
//         }
//     }

    /* -------------------------------------------------------------
     * 13. Property type mismatch – e.g., setting int property with non‑numeric string.
     * ------------------------------------------------------------- */
//     @Test
//     void handle_propertyTypeMismatch_throwsIllegalArgumentException() throws Exception {
//         // GIVEN
//         when(mockParamModel.getName()).thenReturn("intProp");
//         when(mockParamModel.getValue()).thenReturn("${badNumber}");
//         ModelInterpretationContext realMic = spy(new ModelInterpretationContext(mockContext));
//         SimpleBean bean = new SimpleBean();
//         realMic.pushObject(bean);
//         doReturn("intProp").when(realMic).subst("intProp");
//         doReturn("abc").when(realMic).subst("${badNumber}");
//         // Mock PropertySetter to throw when conversion fails.
//         try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> {
//             doThrow(new IllegalArgumentException("cannot convert")).when(mock).setProperty(eq("intProp"), eq("abc"));
//         })) {
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> handler.handle(realMic, mockParamModel));
//             assertEquals("cannot convert", ex.getMessage());
//         }
//     }

    /* -------------------------------------------------------------
     * 14. PropertySetter throws RuntimeException – should be wrapped in ModelHandlerException.
     * ------------------------------------------------------------- */
//     @Test
//     void handle_propertySetterThrowsRuntimeException_isWrapped() throws Exception {
//         // GIVEN
//         when(mockParamModel.getName()).thenReturn("any");
//         when(mockParamModel.getValue()).thenReturn("any");
//         ModelInterpretationContext realMic = spy(new ModelInterpretationContext(mockContext));
//         realMic.pushObject(new SimpleBean());
//         doReturn("any").when(realMic).subst(anyString());
//         try (MockedConstruction<PropertySetter> mocked = mockConstruction(PropertySetter.class, (mock, ctx) -> {
//             doThrow(new IllegalStateException("boom")).when(mock).setProperty(anyString(), anyString());
//         })) {
//             ModelHandlerException ex = assertThrows(ModelHandlerException.class, () -> handler.handle(realMic, mockParamModel));
//             assertTrue(ex.getCause() instanceof IllegalStateException);
//             assertEquals("boom", ex.getCause().getMessage());
//         }
//     }
}