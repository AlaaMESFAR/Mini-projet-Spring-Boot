package spring.stages.dto;

import java.util.List;

import org.springframework.data.domain.Page;

// One page of a list. T is the DTO of one line.
public class PageDTO<T> {

    private final List<T> content;
    private final int page;
    private final int totalPages;

    public PageDTO(Page<T> resultat) {
        this.content = resultat.getContent();
        this.page = resultat.getNumber();
        this.totalPages = resultat.getTotalPages();
    }

    public List<T> getContent() {
        return content;
    }

    public int getPage() {
        return page;
    }

    public int getTotalPages() {
        return totalPages;
    }
}
