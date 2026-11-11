package com.ufund.api.ufundapi.entity;

/**
 * Questions a user can select from when registering
 */
public enum Question {
    MOTHER_MAIDEN_NAME("What is your mother's maiden name?"),
    BIRTH_CITY("What is your birth city?"),
    FAVORITE_COLOR("What is your favorite color?"),
    STUFFED_TOY("What was the name of your first stuffed toy?"),
    FIRST_JOB("What was your first job?"),
    FIRST_PET("What was the name of your first pet?"),
    HIGH_SCHOOL("What was the name of your high school?"),
    FIRST_CAR("What was the make and model of your first car?"),
    SIBLING_MIDDLE_NAME("What is your oldest sibling's middle name?"),
    PARENTS_MEET("In what city or town did your parents meet?");

    private final String question;

    Question(String question) {
        this.question = question;
    }

    public String getQuestion() {
        return question;
    }
}
