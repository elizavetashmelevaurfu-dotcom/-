package urfu.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import urfu.backend.DTO.ResidentialComplexResponse;
import urfu.backend.domain.Renovation;
import urfu.backend.mapper.ResidentialComplexMapper;
import urfu.backend.models.Questionnaire;
import urfu.backend.models.ResidentialComplex;
import urfu.backend.repository.ResidentialComplexRepository;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('BUYER')")
public class ResidentialComplexMatchService {

    private final ResidentialComplexRepository complexRepository;
    private final ResidentialComplexMapper complexMapper;

    @Transactional(readOnly = true)
    public List<ResidentialComplexResponse> findMatches(Questionnaire questionnaire) {
        return complexRepository.findAll().stream()
                .filter(complex -> matches(questionnaire, complex))
                .sorted(Comparator.comparing(
                        ResidentialComplex::getName,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                ))
                .map(complexMapper::toResponse)
                .toList();
    }

    boolean matches(Questionnaire questionnaire, ResidentialComplex complex) {
        if (questionnaire == null || complex == null) {
            return false;
        }
        return matchesApartmentTypes(questionnaire, complex)
                && matchesCity(questionnaire, complex)
                && matchesDistricts(questionnaire, complex)
                && matchesRenovation(questionnaire, complex)
                && matchesFinanceTools(questionnaire, complex)
                && matchesCompletion(questionnaire, complex)
                && matchesArea(questionnaire, complex)
                && matchesPrice(questionnaire, complex);
    }

    private boolean matchesApartmentTypes(Questionnaire questionnaire, ResidentialComplex complex) {
        Set<String> wanted = normalizeSet(questionnaire.getApartmentTypes());
        if (wanted.isEmpty()) {
            return true;
        }
        Set<String> available = new HashSet<>();
        addNormalized(available, complex.getApartmentTypes());
        addNormalized(available, complex.getEuroFormats());
        return intersects(wanted, available);
    }

    private boolean matchesCity(Questionnaire questionnaire, ResidentialComplex complex) {
        Set<String> wanted = normalizeSet(questionnaire.getCities());
        if (wanted.isEmpty()) {
            return true;
        }
        return wanted.contains(normalize(complex.getCity()));
    }

    private boolean matchesDistricts(Questionnaire questionnaire, ResidentialComplex complex) {
        Set<String> wanted = normalizeSet(questionnaire.getDistricts());
        if (wanted.isEmpty()) {
            return true;
        }
        return intersects(wanted, normalizeSet(complex.getDistricts()));
    }

    private boolean matchesRenovation(Questionnaire questionnaire, ResidentialComplex complex) {
        Renovation wanted = questionnaire.getRenovation();
        if (wanted == null) {
            return true;
        }
        if (complex.getRenovationTypes() == null || complex.getRenovationTypes().isEmpty()) {
            return false;
        }
        List<String> aliases = renovationAliases(wanted);
        return complex.getRenovationTypes().stream()
                .map(ResidentialComplexMatchService::canonical)
                .anyMatch(complexValue -> aliases.stream().anyMatch(complexValue::startsWith));
    }

    private boolean matchesFinanceTools(Questionnaire questionnaire, ResidentialComplex complex) {
        Set<String> wanted = normalizeSet(questionnaire.getFinanceTools());
        if (wanted.isEmpty()) {
            return true;
        }
        return intersects(wanted, normalizeSet(complex.getFinancialInstruments()));
    }

    private boolean matchesCompletion(Questionnaire questionnaire, ResidentialComplex complex) {
        Integer minYear = questionnaire.getMinCompletionYear();
        Integer maxYear = questionnaire.getMaxCompletionYear();
        if (minYear == null && maxYear == null) {
            return true;
        }

        Integer year = complex.getCompletionYear();
        Integer quarter = complex.getCompletionQuarter();
        if (year == null || quarter == null || quarter < 1 || quarter > 4) {
            return false;
        }

        Integer wantedQuarter = questionnaire.getCompletionQuarter();
        if (wantedQuarter != null) {
            if (wantedQuarter < 1 || wantedQuarter > 4) {
                return false;
            }
            if (!wantedQuarter.equals(quarter)) {
                return false;
            }
        }

        int from = minYear == null ? Integer.MIN_VALUE : minYear;
        int to = maxYear == null ? Integer.MAX_VALUE : maxYear;
        return year >= from && year <= to;
    }

    private boolean matchesArea(Questionnaire questionnaire, ResidentialComplex complex) {
        Integer wantedMin = questionnaire.getMinArea();
        Integer wantedMax = questionnaire.getMaxArea();
        if (wantedMin == null && wantedMax == null) {
            return true;
        }
        if (complex.getMinArea() == null || complex.getMaxArea() == null) {
            return false;
        }
        long from = wantedMin == null ? Long.MIN_VALUE : wantedMin;
        long to = wantedMax == null ? Long.MAX_VALUE : wantedMax;
        return from <= complex.getMaxArea() && complex.getMinArea() <= to;
    }

    private boolean matchesPrice(Questionnaire questionnaire, ResidentialComplex complex) {
        Long wantedMin = questionnaire.getMinPrice();
        Long wantedMax = questionnaire.getMaxPrice();
        if (wantedMin == null && wantedMax == null) {
            return true;
        }
        if (complex.getMinPrice() == null || complex.getMaxPrice() == null) {
            return false;
        }
        long from = wantedMin == null ? Long.MIN_VALUE : wantedMin;
        long to = wantedMax == null ? Long.MAX_VALUE : wantedMax;
        return from <= complex.getMaxPrice() && complex.getMinPrice() <= to;
    }

    private static List<String> renovationAliases(Renovation renovation) {
        return switch (renovation) {
            case WITHOUT_RENOVATION -> List.of("без отделки");
            case ROUGH -> List.of("черновая");
            case PRE_FINISHING -> List.of("предчистовая");
            case FINISHED -> List.of("чистовая");
            case WITH_REPAIR -> List.of("с ремонтом");
            case WITH_FURNITURE -> List.of("с отделкой и мебелью");
        };
    }

    private static boolean intersects(Set<String> left, Set<String> right) {
        return left.stream().anyMatch(right::contains);
    }

    private static Set<String> normalizeSet(List<String> values) {
        if (values == null) {
            return Set.of();
        }
        return values.stream()
                .map(ResidentialComplexMatchService::normalize)
                .filter(value -> !value.isEmpty())
                .collect(Collectors.toSet());
    }

    private static void addNormalized(Set<String> target, List<String> values) {
        if (values != null) {
            values.stream()
                    .map(ResidentialComplexMatchService::normalize)
                    .filter(value -> !value.isEmpty())
                    .forEach(target::add);
        }
    }

    private static String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
    }

    private static String canonical(String value) {
        if (value == null) {
            return "";
        }
        return value.toLowerCase(Locale.ROOT)
                .replace('ё', 'е')
                .replaceAll("[^\\p{L}\\p{N}]+", " ")
                .trim()
                .replaceAll("\\s+", " ");
    }
}
