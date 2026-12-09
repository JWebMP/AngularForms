package com.jwebmp.angular.forms.enumerations;

/**
 * Valid $error identification fields
 */
public enum InputErrorValidations {
    required,
    email,
    max,
    maxLength,
    min,
    minLength,
    number,
    pattern,
    url,
    date,
    datetimelocal,
    time,
    week,
    month;

    /**
     * Returns the legacy AngularJS style error path.
     *
     * @return {@code $error.} followed by the lower case validation name
     */
    public String toFullString() {
        return "$error." + name().toLowerCase() + "";
    }

    /**
     * Returns the Angular error key used in {@code control.errors?.['key']}.
     *
     * @return the lower case validation name, for example {@code minlength}
     */
    @Override
    public String toString() {
        return name().toLowerCase();
    }
}
