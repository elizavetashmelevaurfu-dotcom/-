package urfu.backend.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import urfu.backend.domain.MortgageApprovalChance;
import urfu.backend.domain.MortgageApprovalFactor;
import urfu.backend.domain.PurchaseTimeframe;
import urfu.backend.domain.Renovation;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Questionnaire_table")
@Getter
@Setter
public class Questionnaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ElementCollection(fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "filter_cities", joinColumns = @JoinColumn(name = "filter_id"))
    @Column(name = "city", nullable = false)
    private List<String> cities = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "filter_districts", joinColumns = @JoinColumn(name = "filter_id"))
    @Column(name = "district", nullable = false)
    private List<String> districts = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "filter_metro_stations", joinColumns = @JoinColumn(name = "filter_id"))
    @Column(name = "station")
    private List<String> metroStations = new ArrayList<>();

    @Column(name = "max_walk_time")
    private int maxWalkTimeToMetro;

    @ElementCollection(fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "filter_apartment_types", joinColumns = @JoinColumn(name = "filter_id"))
    @Column(name = "apartment_type", nullable = false)
    private List<String> apartmentTypes = new ArrayList<>();

    @Column(nullable = false)
    private Integer minArea;

    @Column(nullable = false)
    private Integer maxArea;

    @Column(nullable = false)
    private Integer minFloor;

    @Column(nullable = false)
    private Integer maxFloor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Renovation renovation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PurchaseTimeframe purchaseTimeframe;

    @Column(nullable = false)
    private Integer minCompletionYear;

    @Column(nullable = false)
    private Integer maxCompletionYear;

    @Column(name = "completion_quarter")
    private Integer completionQuarter;

    // ---- поля, добавленные для связки с фронтендом (все nullable, чтобы ddl-auto=update не падал на старых строках) ----
    @Column(length = 100)
    private String name;

    private Boolean nameVisible = Boolean.TRUE;

    private Long minPrice;

    private Long maxPrice;

    @ElementCollection(fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "filter_finance_tools", joinColumns = @JoinColumn(name = "filter_id"))
    @Column(name = "tool")
    private List<String> financeTools = new ArrayList<>();

    @Column(length = 500)
    private String financeComment;

    private Long monthlyPayment;

    // ---- первый взнос, материнский капитал и вопросы по ипотеке ----
    @Column(name = "has_down_payment")
    private Boolean hasDownPayment;

    @Column(name = "down_payment_amount")
    private Long downPaymentAmount;

    @Column(name = "has_maternity_capital")
    private Boolean hasMaternityCapital;

    @ElementCollection(fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "filter_mortgage_approval_chances", joinColumns = @JoinColumn(name = "filter_id"))
    @Column(name = "chance", nullable = false)
    @Enumerated(EnumType.STRING)
    private List<MortgageApprovalChance> mortgageApprovalChances = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    @CollectionTable(name = "filter_mortgage_factors", joinColumns = @JoinColumn(name = "filter_id"))
    @Column(name = "factor", nullable = false)
    @Enumerated(EnumType.STRING)
    private List<MortgageApprovalFactor> mortgageApprovalFactors = new ArrayList<>();

    private Boolean active = Boolean.TRUE;

    private Instant createdAt;
}
