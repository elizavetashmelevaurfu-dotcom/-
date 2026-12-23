package urfu.backend.domain;


public enum MortgageApprovalFactor {
    OFFICIAL_EMPLOYMENT("Официальное трудоустройство"),
    INCOME_LEVEL("Уровень дохода"),
    CREDIT_HISTORY("Кредитная история"),
    EXISTING_LOANS("Действующие кредиты"),
    AGE("Возраст"),
    FAMILY_STATUS("Семейное положение и дети"),
    REGION("Регион проживания и работы"),
    PROPERTY_TYPE("Тип недвижимости"),
    UNSURE("Затрудняюсь ответить");

    private final String label;

    MortgageApprovalFactor(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
