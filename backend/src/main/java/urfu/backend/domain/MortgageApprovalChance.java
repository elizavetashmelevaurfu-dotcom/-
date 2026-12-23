package urfu.backend.domain;

public enum MortgageApprovalChance {
    HIGH("Высокие"),
    MEDIUM("Средние"),
    LOW("Низкие"),
    UNSURE("Затрудняюсь ответить");

    private final String label;

    MortgageApprovalChance(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
