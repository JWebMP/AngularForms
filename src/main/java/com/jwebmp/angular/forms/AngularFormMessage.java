package com.jwebmp.angular.forms;

import com.jwebmp.angular.forms.enumerations.InputErrorValidations;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.base.html.Paragraph;

/**
 * One validation message, shown only while the named form control has the given Angular error key
 * ({@code field.errors?.['key']}).
 *
 * @param <J> the self type, for fluent chaining
 */
public class AngularFormMessage<J extends AngularFormMessage<J>> extends DivSimple<J> {
    private final InputErrorValidations validations;
    private final String messageString;
    private String fieldName;
    private InputErrorValidations error;
    private String errorMessage;

    /**
     * Creates a message for a validation of a named form control.
     *
     * @param validations   the validation whose error key shows the message
     * @param messageString the text to show
     * @param fieldName     the template reference name of the control, for example {@code email}
     */
    public AngularFormMessage(InputErrorValidations validations, String messageString, String fieldName) {
        this.validations = validations;
        this.messageString = messageString;
        this.fieldName = fieldName;
    }

    /**
     * Returns the error.
     *
     * @return the error, or null when it has not been set
     */
    public InputErrorValidations getError() {
        return error;
    }

    /**
     * Sets the error.
     *
     * @param error the error, or null to leave it unset
     * @return this instance
     */
    public J setError(InputErrorValidations error) {
        this.error = error;
        return (J) this;
    }

    /**
     * Returns the error message.
     *
     * @return the error message, or null when it has not been set
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    /**
     * Sets the error message.
     *
     * @param errorMessage the error message, or null to leave it unset
     * @return this instance
     */
    public J setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
        return (J) this;
    }

    @Override
    protected void init() {
        // an explicit error wins; otherwise the validation the message was created for is used
        InputErrorValidations shown = error != null ? error : validations;
        addAttribute("*ngIf", fieldName + ".errors?.['" + shown + "']");
        add(new Paragraph<>().setText(messageString).setTextOnly(true));
        super.init();
    }
}
