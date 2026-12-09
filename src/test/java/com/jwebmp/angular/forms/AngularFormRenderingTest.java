package com.jwebmp.angular.forms;

import com.jwebmp.angular.forms.enumerations.InputErrorValidations;
import com.jwebmp.core.base.ajax.AjaxCall;
import com.jwebmp.core.base.ajax.AjaxResponse;
import com.jwebmp.core.base.angular.client.annotations.angular.NgDataService;
import com.jwebmp.core.base.angular.client.annotations.angular.NgDataType;
import com.jwebmp.core.base.angular.client.annotations.angular.NgServiceProvider;
import com.jwebmp.core.base.angular.client.annotations.components.NgInput;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportModule;
import com.jwebmp.core.base.angular.client.services.interfaces.INgDataService;
import com.jwebmp.core.base.angular.client.services.interfaces.INgDataType;
import com.jwebmp.core.base.angular.client.services.interfaces.INgServiceProvider;
import com.jwebmp.core.base.angular.client.DynamicData;
import com.jwebmp.core.base.html.Input;
import com.jwebmp.core.base.html.inputs.InputTextType;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AngularFormRenderingTest {

    @NgDataService("saveCustomer")
    static class SaveCustomerService implements INgDataService<SaveCustomerService> {
        @Override
        public DynamicData getData(AjaxCall<?> call, AjaxResponse<?> response) {
            return new DynamicData();
        }
    }

    @NgDataType
    static class CustomerData implements INgDataType<CustomerData> {}

    @NgServiceProvider(
            variableName = "customer",
            referenceName = "customerService",
            value = SaveCustomerService.class,
            dataType = CustomerData.class)
    static class CustomerProvider implements INgServiceProvider<CustomerProvider> {}

    @NgInput(value = "notes", additionalData = true)
    @NgInput(value = "nickname")
    static class CustomerForm extends AngularForm<CustomerForm> {
        CustomerForm(INgServiceProvider<?> provider) {
            super("customerForm", provider);
        }
    }

    private static String norm(String markup) {
        return markup.replace("\r", "").replaceAll("\\s*\n\\s*", "").replaceAll(" id=\"[^\"]*\"", "");
    }

    @Test
    void theFormDeclaresItsTemplateReferenceSoControlsCanBeValidated() {
        AngularForm<?> form = new AngularForm<>("customerForm", null);

        String markup = form.toString(true);

        assertTrue(markup.contains("#customerForm=\"ngForm\""), markup);
        assertTrue(markup.startsWith("<form"), markup);
    }

    @Test
    void theFormImportsTheAngularFormsModule() {
        assertTrue(Arrays.stream(AngularForm.class.getAnnotationsByType(NgImportModule.class))
                .anyMatch(a -> a.value().equals("FormsModule")));
    }

    @Test
    void withoutADataProviderNoSubmitMethodIsGenerated() {
        AngularForm<?> form = new AngularForm<>("f", null);

        assertTrue(form.methods().stream().noneMatch(m -> m.contains("onSubmit")), form.methods().toString());
        assertNull(form.getFormDataProvider());
        assertEquals("formDataProvider", form.getServiceName());
    }

    @Test
    void aDataProviderGeneratesAnOnSubmitMethodThatSendsTheProvidersVariable() {
        CustomerForm form = new CustomerForm(new CustomerProvider());

        List<String> methods = form.methods();

        String submit = methods.stream().filter(m -> m.startsWith("onSubmit() {")).findFirst().orElseThrow();
        assertTrue(submit.contains("this.customerService.sendData(this.customerService.customer);"), submit);
        assertEquals("customerService", form.getServiceName());
    }

    @Test
    void onlyInputsMarkedAsAdditionalDataAreCopiedOntoTheProviderBeforeSending() {
        CustomerForm form = new CustomerForm(new CustomerProvider());

        String submit = form.methods().stream().filter(m -> m.startsWith("onSubmit() {")).findFirst().orElseThrow();

        assertTrue(submit.contains("this.customerService.additionalData.notes = this.notes;"), submit);
        assertFalse(submit.contains("nickname"), submit);
        assertTrue(submit.indexOf("additionalData.notes") < submit.indexOf("sendData"), "data is attached before it is sent");
    }

    @Test
    void settingTheProviderAgainReplacesItAndNullClearsTheSubmitMethod() {
        CustomerForm form = new CustomerForm(new CustomerProvider());

        assertSame(form, form.setFormDataProvider(null));

        assertNull(form.getFormDataProvider());
        assertTrue(form.methods().stream().noneMatch(m -> m.contains("onSubmit")));
    }

    @Test
    void validationMessagesAreShownWhenTheNamedFieldHasThatAngularErrorKey() {
        AngularFormMessage<?> message = new AngularFormMessage<>(InputErrorValidations.minLength, "Too short", "password");
        message.setError(InputErrorValidations.minLength);

        assertEquals(
                "<div *ngIf=\"password.errors?.['minlength']\">Too short</div>",
                norm(message.toString(true)));
    }

    @Test
    void aMessageThatWasNeverGivenAnExplicitErrorUsesTheValidationItWasCreatedWith() {
        // regression: rendering used to fail with a NullPointerException unless setError had been called
        AngularFormMessage<?> message = new AngularFormMessage<>(InputErrorValidations.required, "Required", "email");

        String markup = assertDoesNotThrow(() -> norm(message.toString(true)));

        assertTrue(markup.contains("*ngIf=\"email.errors?.['required']\""), markup);
    }

    @Test
    void theMessageContainerShowsOnlyForATouchedInvalidFieldAndKeepsTheMessagesInOrder() {
        Input<?, ?> input = new InputTextType<>().setName("email");
        AngularFormMessages<?> messages = new AngularFormMessages<>(input);
        assertSame(messages, messages.addMessage(InputErrorValidations.required, "Email is required")
                .addMessage(InputErrorValidations.email, "Not an email", true));

        String markup = norm(messages.toString(true));

        assertTrue(markup.startsWith("<div *ngIf=\"email.touched && email.invalid\">"), markup);
        assertTrue(markup.contains("<div *ngIf=\"email.errors?.['required']\">Email is required</div>"), markup);
        assertTrue(markup.contains("<div *ngIf=\"email.errors?.['email']\">Not an email</div>"), markup);
        assertTrue(markup.indexOf("Email is required") < markup.indexOf("Not an email"), markup);
    }

    @Test
    void aMessageContainerWithoutMessagesStillRendersTheVisibilityCondition() {
        Input<?, ?> input = new InputTextType<>().setName("age");

        assertEquals("<div *ngIf=\"age.touched && age.invalid\"></div>", norm(new AngularFormMessages<>(input).toString(true)));
    }

    @Test
    void theErrorKeysAreTheLowerCaseAngularValidatorNames() {
        assertEquals("minlength", InputErrorValidations.minLength.toString());
        assertEquals("maxlength", InputErrorValidations.maxLength.toString());
        assertEquals("required", InputErrorValidations.required.toString());
        assertEquals("$error.pattern", InputErrorValidations.pattern.toFullString());
    }
}
