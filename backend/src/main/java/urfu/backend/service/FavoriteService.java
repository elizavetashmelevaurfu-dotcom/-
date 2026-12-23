package urfu.backend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import urfu.backend.DTO.ResidentialComplexResponse;
import urfu.backend.exciption.ResidentialComplexNotFoundException;
import urfu.backend.mapper.ResidentialComplexMapper;
import urfu.backend.models.ResidentialComplex;
import urfu.backend.models.User;
import urfu.backend.repository.ResidentialComplexRepository;
import urfu.backend.repository.UserRepository;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@PreAuthorize("hasRole('BUYER')")
public class FavoriteService {

    private final UserRepository userRepository;
    private final ResidentialComplexRepository complexRepository;
    private final ResidentialComplexMapper complexMapper;

    @Transactional(readOnly = true)
    public List<ResidentialComplexResponse> listFavorites() {
        User user = getCurrentUser();
        return user.getFavoriteComplexes().stream()
                .sorted(Comparator.comparing(
                        ResidentialComplex::getName,
                        String.CASE_INSENSITIVE_ORDER
                ))
                .map(complexMapper::toResponse)
                .toList();
    }

    @Transactional
    public void addFavorite(UUID complexId) {
        User user = getCurrentUser();
        ResidentialComplex complex = complexRepository.findById(complexId)
                .orElseThrow(() -> new ResidentialComplexNotFoundException(complexId));
        user.getFavoriteComplexes().add(complex);
    }

    @Transactional
    public void removeFavorite(UUID complexId) {
        User user = getCurrentUser();
        user.getFavoriteComplexes().removeIf(complex -> complex.getId().equals(complexId));
    }

    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found in DB"));
    }
}
