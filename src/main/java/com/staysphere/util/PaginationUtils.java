package com.staysphere.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

public final class PaginationUtils {

    private static final int MAX_PAGE_SIZE = 50;

    private PaginationUtils() {
    }

    public static Pageable createPageable(int page,
                                          int size,
                                          String sortBy,
                                          String direction,
                                          Set<String> allowedSortFields,
                                          String defaultSortField) {
        int safePage = Math.max(0, page);
        int safeSize = (size <= 0) ? 10 : Math.min(size, MAX_PAGE_SIZE);

        String field = (sortBy != null && allowedSortFields.contains(sortBy))
                ? sortBy
                : defaultSortField;

        Sort.Direction sortDir = "asc".equalsIgnoreCase(direction)
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        return PageRequest.of(safePage, safeSize, Sort.by(sortDir, field));
    }
}