package com.jwebmp.angular.forms;

import com.guicedee.client.utils.Pair;
import com.jwebmp.angular.forms.enumerations.InputErrorValidations;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.base.html.Input;

import java.util.ArrayList;
import java.util.List;

/**
 * The validation message container of an input: shown while the control is touched and invalid, holding one
 * {@link AngularFormMessage} per registered validation, in the order they were added.
 *
 * @param <J> the self type, for fluent chaining
 */
public class AngularFormMessages<J extends AngularFormMessages<J>> extends DivSimple<J> {
    private Input<?, ?> input;
    private List<Pair<InputErrorValidations, String>> formMessages = new ArrayList<>();

    /**
     * Creates the message container for an input; the input's name is the template reference used in the conditions.
     *
     * @param input the input whose validation messages are shown
     */
    public AngularFormMessages(Input<?, ?> input) {
        this.input = input;
    }

    /**
     * Adds a message for a validation; the inline flag is ignored.
     *
     * @param validations   the validation whose error key shows the message
     * @param messageString the text to show
     * @param inline        ignored, kept for compatibility
     * @return this container
     */
    public J addMessage(InputErrorValidations validations, String messageString, boolean inline) {
        return addMessage(validations, messageString);
    }

    /**
     * Adds a message for a validation.
     *
     * @param validations   the validation whose error key shows the message
     * @param messageString the text to show
     * @return this container
     */
    @SuppressWarnings("unchecked")
    public J addMessage(InputErrorValidations validations, String messageString) {
        formMessages.add(Pair.of(validations, messageString));

        return (J) this;
    }

    @Override
    protected void init() {
        if (!isInitialized()) {
            addAttribute("*ngIf", input.getName() + ".touched && " + input.getName() + ".invalid");
            for (Pair<InputErrorValidations, String> formMessage : formMessages) {
                AngularFormMessage<?> message =
                        new AngularFormMessage<>(formMessage.getKey(), formMessage.getValue(), input.getName());
                message.setError(formMessage.getKey());
                message.setErrorMessage(formMessage.getValue());
                add(message);
            }
        }
        super.init();
    }

    /**
     * Returns the input.
     *
     * @return the input, or null when it has not been set
     */
    public Input<?, ?> getInput() {
        return input;
    }

    /**
     * Sets the input.
     *
     * @param input the input, or null to leave it unset
     * @return this instance
     */
    public J setInput(Input<?, ?> input) {
        this.input = input;
        return (J) this;
    }
}
