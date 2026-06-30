package com.smartstore.dto.response;

import lombok.*;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * ============================================================
 *  PAGINATED RESPONSE WRAPPER
 * ============================================================
 *
 *  Wraps Spring's Page<T> into a clean JSON response:
 *  {
 *    "content": [...],
 *    "page": 0,
 *    "size": 10,
 *    "totalElements": 150,
 *    "totalPages": 15,
 *    "last": false
 *  }
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {

    private List<T> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean last;
    private boolean first;

    public static <T> PageResponse<T> from(Page<T> springPage) {
        return new PageResponse<>(
                springPage.getContent(),
                springPage.getNumber(),
                springPage.getSize(),
                springPage.getTotalElements(),
                springPage.getTotalPages(),
                springPage.isLast(),
                springPage.isFirst()
        );
    }
}
