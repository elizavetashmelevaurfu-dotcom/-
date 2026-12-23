package urfu.backend.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import urfu.backend.DTO.ResidentialComplexResponse;
import urfu.backend.service.FavoriteService;

import java.util.List;
import java.util.UUID;

@Tag(name = "Favorite-controller")
@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @Operation(summary = "Избранные ЖК текущего покупателя")
    @GetMapping
    public List<ResidentialComplexResponse> listFavorites() {
        return favoriteService.listFavorites();
    }

    @Operation(summary = "Добавить ЖК в избранное")
    @PostMapping("/{complexId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addFavorite(@PathVariable UUID complexId) {
        favoriteService.addFavorite(complexId);
    }

    @Operation(summary = "Удалить ЖК из избранного")
    @DeleteMapping("/{complexId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeFavorite(@PathVariable UUID complexId) {
        favoriteService.removeFavorite(complexId);
    }
}
