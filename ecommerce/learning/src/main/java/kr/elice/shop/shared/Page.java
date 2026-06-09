package kr.elice.shop.shared;

import java.util.List;

/**
 * 공용 페이징 값 객체입니다. 1-based 페이지 번호를 사용하며,
 * 전체 목록을 받아 해당 페이지 구간을 잘라 줍니다.
 */
public record Page<T>(List<T> items, long total, int page, int size, int pages) {

    public static <T> Page<T> of(List<T> all, int page, int size) {
        int safePage = page < 1 ? 1 : page;
        int safeSize = size < 1 ? 20 : size;
        long total = all.size();
        int pages = (int) Math.ceil((double) total / safeSize);
        int from = Math.min((safePage - 1) * safeSize, all.size());
        int to = Math.min(from + safeSize, all.size());
        return new Page<>(List.copyOf(all.subList(from, to)), total, safePage, safeSize, pages);
    }

    public <R> Page<R> map(java.util.function.Function<T, R> mapper) {
        return new Page<>(items.stream().map(mapper).toList(), total, page, size, pages);
    }
}
