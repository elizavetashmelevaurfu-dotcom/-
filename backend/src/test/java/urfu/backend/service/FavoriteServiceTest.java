package urfu.backend.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import urfu.backend.DTO.ResidentialComplexResponse;
import urfu.backend.exciption.ResidentialComplexNotFoundException;
import urfu.backend.mapper.ResidentialComplexMapper;
import urfu.backend.models.ResidentialComplex;
import urfu.backend.models.User;
import urfu.backend.models.UserRole;
import urfu.backend.repository.ResidentialComplexRepository;
import urfu.backend.repository.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private ResidentialComplexRepository complexRepository;

    private FavoriteService service;
    private User buyer;

    @BeforeEach
    void setUp() {
        service = new FavoriteService(
                userRepository,
                complexRepository,
                new ResidentialComplexMapper()
        );
        buyer = new User();
        buyer.setId(UUID.randomUUID());
        buyer.setUsername("buyer1");
        buyer.setEmail("buyer@example.com");
        buyer.setRole(UserRole.BUYER);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(buyer.getUsername(), null, List.of())
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void listFavoritesReturnsComplexesSortedByName() {
        authenticate();
        ResidentialComplex beta = complex("ЖК Бета");
        ResidentialComplex alpha = complex("ЖК Альфа");
        buyer.getFavoriteComplexes().add(beta);
        buyer.getFavoriteComplexes().add(alpha);

        List<ResidentialComplexResponse> result = service.listFavorites();

        assertThat(result).extracting(ResidentialComplexResponse::name)
                .containsExactly("ЖК Альфа", "ЖК Бета");
    }

    @Test
    void addFavoriteStoresComplexInUserFavorites() {
        authenticate();
        ResidentialComplex complex = complex("ЖК Пример");
        when(complexRepository.findById(complex.getId())).thenReturn(Optional.of(complex));

        service.addFavorite(complex.getId());

        assertThat(buyer.getFavoriteComplexes()).containsExactly(complex);
    }

    @Test
    void addFavoriteRejectsMissingComplex() {
        authenticate();
        UUID unknownId = UUID.randomUUID();
        when(complexRepository.findById(unknownId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addFavorite(unknownId))
                .isInstanceOf(ResidentialComplexNotFoundException.class)
                .hasMessageContaining(unknownId.toString());
        assertThat(buyer.getFavoriteComplexes()).isEmpty();
    }

    @Test
    void addFavoriteTwiceDoesNotCreateDuplicate() {
        authenticate();
        ResidentialComplex complex = complex("ЖК Пример");
        when(complexRepository.findById(complex.getId())).thenReturn(Optional.of(complex));

        service.addFavorite(complex.getId());
        service.addFavorite(complex.getId());

        assertThat(buyer.getFavoriteComplexes()).containsExactly(complex);
    }

    @Test
    void removeFavoriteRemovesComplex() {
        authenticate();
        ResidentialComplex complex = complex("ЖК Пример");
        buyer.getFavoriteComplexes().add(complex);

        service.removeFavorite(complex.getId());

        assertThat(buyer.getFavoriteComplexes()).isEmpty();
    }

    @Test
    void removeFavoriteIsIdempotent() {
        authenticate();

        service.removeFavorite(UUID.randomUUID());

        assertThat(buyer.getFavoriteComplexes()).isEmpty();
        verify(complexRepository, never()).findById(any());
    }

    private void authenticate() {
        when(userRepository.findByUsername(buyer.getUsername())).thenReturn(Optional.of(buyer));
    }

    private static ResidentialComplex complex(String name) {
        ResidentialComplex complex = new ResidentialComplex();
        complex.setId(UUID.randomUUID());
        complex.setName(name);
        return complex;
    }
}
