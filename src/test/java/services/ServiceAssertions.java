package services;

import java.util.List;
import java.util.function.ToLongFunction;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

final class ServiceAssertions {
    private ServiceAssertions() {
    }

    static <T> List<Long> idsInRange(List<T> rows, ToLongFunction<T> id, long from, long to) {
        return rows.stream().mapToLong(id).filter(value -> value >= from && value <= to).boxed()
                .collect(Collectors.toList());
    }

    static <T> void assertSortedById(List<T> rows, ToLongFunction<T> id) {
        for (int i = 1; i < rows.size(); i++) {
            long previous = id.applyAsLong(rows.get(i - 1));
            long current = id.applyAsLong(rows.get(i));
            assertTrue(previous < current, "findAll() is not ordered by id: " + previous + " before " + current);
        }
    }
}
