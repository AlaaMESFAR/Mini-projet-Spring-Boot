package spring.stages.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

public class Pagination {

    public static final int TAILLE_PAGE = 6;

    // A page number that does not exist is replaced by the nearest existing page.
    // Sorting also by id keeps a stable order when two lines have the same value.
    public static PageRequest creer(int page, long nombreLignes, String tri) {
        int dernierePage = 0;
        if (nombreLignes > 0) {
            dernierePage = (int) ((nombreLignes - 1) / TAILLE_PAGE);
        }
        int pageExistante = Math.max(0, Math.min(page, dernierePage));
        return PageRequest.of(pageExistante, TAILLE_PAGE, Sort.by(tri, "id"));
    }
}
